package ui;

import model.User;
import service.Hospital;

public class ReceptionistMenu extends Menu {
    public ReceptionistMenu(Hospital hospital, User user) { super(hospital, user); }

    @Override
    public void run() {
        int c;
        while ((c = choose("RECEPTIONIST MENU (0 = Logout)", "Patient Management", "Appointment Management",
                "Billing and Payments", "Hospital Reports", "Change Password")) != 0) {
            switch (c) {
                case 1 -> managePatients(false);
                case 2 -> manageAppointments();
                case 3 -> manageBilling();
                case 4 -> reports();
                default -> changePassword();
            }
        }
    }
}
