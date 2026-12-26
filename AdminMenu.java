package ui;

import model.User;
import service.Hospital;

public class AdminMenu extends Menu {
    public AdminMenu(Hospital hospital, User user) { super(hospital, user); }

    @Override
    public void run() {
        int c;
        while ((c = choose("ADMIN MENU (0 = Logout)", "Patient Management", "Staff Management",
                "Appointment Management", "Medical Records", "Prescriptions", "Billing and Payments",
                "Hospital Reports", "User Accounts", "Change Password")) != 0) {
            switch (c) {
                case 1 -> managePatients(true);
                case 2 -> manageStaff();
                case 3 -> manageAppointments();
                case 4 -> manageRecords();
                case 5 -> managePrescriptions();
                case 6 -> manageBilling();
                case 7 -> reports();
                case 8 -> manageUsers();
                default -> changePassword();
            }
        }
    }

    private void manageStaff() {
        int c;
        while ((c = choose("STAFF MANAGEMENT", "Add doctor", "Add nurse", "View all",
                "Update name/phone", "Delete")) != 0) {
            int choice = c;
            attempt(() -> {
                if (choice == 1) {
                    System.out.println("Added: " + hospital.staff.addDoctor(ask("Full name"), ask("Phone"),
                            ask("Department"), ask("Salary"), ask("Specialization")).displayDetails());
                }
                if (choice == 2) {
                    System.out.println("Added: " + hospital.staff.addNurse(ask("Full name"), ask("Phone"),
                            ask("Nursing department"), ask("Salary")).displayDetails());
                }
                if (choice == 3) show(hospital.staff.all());
                if (choice == 4) {
                    hospital.staff.updateContact(ask("Staff ID"), ask("New name"), ask("New phone"));
                    System.out.println("Updated.");
                }
                if (choice == 5) {
                    hospital.staff.delete(ask("Staff ID"));
                    System.out.println("Deleted.");
                }
            });
        }
    }

    private void manageUsers() {
        int c;
        while ((c = choose("USER ACCOUNTS", "Create account", "View accounts", "Disable", "Enable")) != 0) {
            int choice = c;
            attempt(() -> {
                if (choice == 1) {
                    String name = ask("Username");
                    String password = ask("Password (8+ characters)");
                    String role = ask("Role (ADMIN/RECEPTIONIST/DOCTOR)").toUpperCase();
                    String staffId = role.equals("DOCTOR") ? ask("Doctor ID") : "-";
                    hospital.auth.createUser(name, password, role, staffId);
                    System.out.println("Account created.");
                }
                if (choice == 2) show(hospital.auth.allUsers());
                if (choice == 3 || choice == 4) {
                    hospital.auth.setActive(ask("Username"), choice == 4, user);
                    System.out.println("Done.");
                }
            });
        }
    }
}