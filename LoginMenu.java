package ui;

import model.User;
import service.Hospital;

public class LoginMenu {
    private final Hospital hospital;

    public LoginMenu(Hospital hospital) { this.hospital = hospital; }

    public void run() {
        while (hospital.auth.noUsersYet()) {
            System.out.println("\nFirst run: create the administrator account.");
            Menu.attempt(() -> hospital.auth.createUser(Menu.ask("Username"),
                    Menu.askPassword("Password (8+ characters)"), "ADMIN", "-"));
        }
        while (true) {
            System.out.println("\n========================================");
            System.out.println("     ABC HOSPITAL MANAGEMENT SYSTEM");
            System.out.println("========================================");
            System.out.println("1. Login\n2. Exit");
            String choice = Menu.ask("Enter your choice");
            if (choice.equals("2")) {
                System.out.println("Goodbye.");
                return;
            }
            if (!choice.equals("1")) {
                System.out.println("Invalid option. Try again.");
                continue;
            }
            Menu.attempt(this::login);
        }
    }

    private void login() {
        User user = hospital.auth.login(Menu.ask("Username"), Menu.askPassword("Password"));
        if (user == null) {
            System.out.println("Access denied.");
            return;
        }
        Menu menu = switch (user.getRole()) {
            case "ADMIN" -> new AdminMenu(hospital, user);
            case "RECEPTIONIST" -> new ReceptionistMenu(hospital, user);
            case "DOCTOR" -> new DoctorMenu(hospital, user);
            default -> throw new IllegalArgumentException("Unknown role.");
        };
        menu.run();
    }
}
