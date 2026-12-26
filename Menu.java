package ui;

import java.io.*;
import java.util.List;
import model.*;
import service.Hospital;

/** Shared input helpers and the screens used by more than one role. */
public abstract class Menu {
    private static final BufferedReader IN = new BufferedReader(new InputStreamReader(System.in));
    protected final Hospital hospital;
    protected final User user;

    protected Menu(Hospital hospital, User user) {
        this.hospital = hospital;
        this.user = user;
    }

    static String ask(String label) {
        System.out.print(label + ": ");
        try {
            String line = IN.readLine();
            if (line == null) System.exit(0); // input closed
            return line.trim();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static String askPassword(String label) {
        Console console = System.console();
        if (console == null) return ask(label);
        char[] typed = console.readPassword("%s (hidden): ", label);
        if (typed == null) System.exit(0);
        return new String(typed);
    }

    /** Shows the options and returns the number chosen. 0 means go back. */
    static int choose(String title, String... options) {
        while (true) {
            System.out.println("\n===== " + title + " =====");
            for (int i = 0; i < options.length; i++) System.out.println((i + 1) + ". " + options[i]);
            System.out.println("0. Back");
            String input = ask("Enter your choice");
            for (int i = 0; i <= options.length; i++) {
                if (input.equals(String.valueOf(i))) return i;
            }
            System.out.println("Invalid option. Try again.");
        }
    }

    /** Runs one action and shows a friendly message if it fails. */
    static void attempt(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (UncheckedIOException e) {
            System.out.println("File error: " + e.getCause().getMessage());
        }
    }

    static void show(List<?> items) {
        if (items.isEmpty()) System.out.println("No records found.");
        for (Object item : items) {
            System.out.println(item instanceof Person p ? p.displayDetails() : item.toString());
        }
    }

    public abstract void run();

    protected void changePassword() {
        attempt(() -> {
            hospital.auth.changePassword(user, askPassword("Current password"), askPassword("New password"));
            System.out.println("Password changed.");
        });
    }

    protected void viewPatients() {
        int c;
        while ((c = choose("FIND PATIENTS", "View all", "Search by ID", "Search by name")) != 0) {
            int choice = c;
            attempt(() -> {
                if (choice == 1) show(hospital.patients.all());
                if (choice == 2) System.out.println(hospital.patients.get(ask("Patient ID")).displayDetails());
                if (choice == 3) show(hospital.patients.searchByName(ask("Name")));
            });
        }
    }

    protected void managePatients(boolean canDelete) {
        int c;
        while ((c = choose("PATIENT MANAGEMENT", "Register", "Find / view", "Update", "Delete")) != 0) {
            int choice = c;
            attempt(() -> {
                if (choice == 1) {
                    Patient p = hospital.patients.register(ask("Full name"), gender(ask("Gender (M/F)")),
                            ask("Date of birth (YYYY-MM-DD)"), ask("Phone"), ask("Address"));
                    System.out.println("Registered. Patient ID: " + p.getPersonId());
                }
                if (choice == 2) viewPatients();
                if (choice == 3) {
                    Patient p = hospital.patients.get(ask("Patient ID"));
                    System.out.println("Press Enter to keep the current value.");
                    p.setFullName(keep("Name", p.getFullName()));
                    p.setPhoneNumber(keep("Phone", p.getPhoneNumber()));
                    p.setAddress(keep("Address", p.getAddress()));
                    hospital.patients.update(p);
                    System.out.println("Updated.");
                }
                if (choice == 4) {
                    if (!canDelete) throw new IllegalArgumentException("Only an administrator can delete patients.");
                    String id = ask("Patient ID");
                    if (ask("Type YES to delete").equals("YES")) {
                        hospital.patients.delete(id);
                        System.out.println("Deleted.");
                    }
                }
            });
        }
    }

    private static String gender(String input) {
        if (input.equalsIgnoreCase("M") || input.equalsIgnoreCase("Male")) return "Male";
        if (input.equalsIgnoreCase("F") || input.equalsIgnoreCase("Female")) return "Female";
        return input;
    }

    private static String keep(String label, String current) {
        String value = ask(label + " [" + current + "]");
        return value.isEmpty() ? current : value;
    }

    protected void manageAppointments() {
        int c;
        while ((c = choose("APPOINTMENTS", "Book", "View all", "Search by patient ID", "Reschedule", "Cancel")) != 0) {
            int choice = c;
            attempt(() -> {
                if (choice == 1) {
                    String pid = hospital.patients.get(ask("Patient ID")).getPersonId();
                    String date = ask("Date (YYYY-MM-DD)");
                    String time = ask("Time (HH:MM)");
                    List<Doctor> free = hospital.appointments.availableDoctors(date, time);
                    if (free.isEmpty()) throw new IllegalArgumentException("No doctor is available then.");
                    System.out.println("Available doctors:");
                    show(free);
                    System.out.println("Booked: " + hospital.appointments.book(pid, ask("Doctor ID"), date, time));
                }
                if (choice == 2) show(hospital.appointments.all());
                if (choice == 3) show(hospital.appointments.forPatient(ask("Patient ID")));
                if (choice == 4) {
                    hospital.appointments.reschedule(ask("Appointment ID"), ask("New date (YYYY-MM-DD)"),
                            ask("New time (HH:MM)"));
                    System.out.println("Rescheduled.");
                }
                if (choice == 5) {
                    hospital.appointments.cancel(ask("Appointment ID"));
                    System.out.println("Cancelled.");
                }
            });
        }
    }

    private String doctorId() {
        return user.getRole().equals("DOCTOR") ? user.getStaffId() : ask("Doctor ID");
    }

    protected void manageRecords() {
        int c;
        while ((c = choose("MEDICAL RECORDS", "Add record", "View patient history")) != 0) {
            int choice = c;
            attempt(() -> {
                String pid = hospital.patients.get(ask("Patient ID")).getPersonId();
                if (choice == 1) {
                    hospital.records.addRecord(pid, doctorId(), ask("Symptoms"), ask("Diagnosis"), ask("Treatment"));
                    System.out.println("Record saved.");
                } else {
                    show(hospital.records.history(pid));
                }
            });
        }
    }

    protected void managePrescriptions() {
        int c;
        while ((c = choose("PRESCRIPTIONS", "Add prescription", "View patient prescriptions")) != 0) {
            int choice = c;
            attempt(() -> {
                String pid = hospital.patients.get(ask("Patient ID")).getPersonId();
                if (choice == 1) {
                    hospital.records.prescribe(pid, doctorId(), ask("Medication"), ask("Dosage"));
                    System.out.println("Prescription saved.");
                } else {
                    show(hospital.records.prescriptions(pid));
                }
            });
        }
    }

    protected void manageBilling() {
        int c;
        while ((c = choose("BILLING AND PAYMENTS", "Create bill", "Record payment",
                "Patient bills and balances", "Patient payment history")) != 0) {
            int choice = c;
            attempt(() -> {
                if (choice == 1) {
                    System.out.println("Created: " + hospital.billing.createBill(ask("Patient ID"),
                            ask("Description"), ask("Amount")));
                }
                if (choice == 2) {
                    String id = hospital.billing.getBill(ask("Bill ID")).getId();
                    System.out.println("Outstanding: " + hospital.billing.outstanding(id).toPlainString());
                    System.out.println("Saved: " + hospital.billing.pay(id, ask("Amount paid"),
                            ask("Method (Cash/Card/Transfer)")));
                }
                if (choice == 3) {
                    List<Bill> bills = hospital.billing.billsFor(ask("Patient ID"));
                    if (bills.isEmpty()) System.out.println("No records found.");
                    for (Bill b : bills) {
                        System.out.println(b + " | owes " + hospital.billing.outstanding(b.getId()).toPlainString());
                    }
                }
                if (choice == 4) show(hospital.billing.paymentsFor(ask("Patient ID")));
            });
        }
    }

    protected void reports() {
        int c;
        while ((c = choose("REPORTS", "Patient list", "Appointment list", "Daily payments", "Payment summary")) != 0) {
            int choice = c;
            attempt(() -> {
                if (choice == 1) show(hospital.patients.all());
                if (choice == 2) show(hospital.appointments.all());
                if (choice == 3) {
                    var payments = hospital.billing.paymentsOn(ask("Date (YYYY-MM-DD)"));
                    show(payments);
                    System.out.println("Total: " + service.BillingService.total(payments).toPlainString());
                }
                if (choice == 4) {
                    var billed = hospital.billing.allBills().stream().map(Bill::getAmount)
                            .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
                    var paid = service.BillingService.total(hospital.billing.allPayments());
                    System.out.println("Total billed: " + billed.toPlainString());
                    System.out.println("Total paid:   " + paid.toPlainString());
                    System.out.println("Outstanding:  " + billed.subtract(paid).toPlainString());
                }
            });
        }
    }
}
