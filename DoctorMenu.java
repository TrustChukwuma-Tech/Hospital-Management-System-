package ui;

import model.User;
import service.Hospital;

public class DoctorMenu extends Menu {
    public DoctorMenu(Hospital hospital, User user) { super(hospital, user); }

    @Override
    public void run() {
        int c;
        while ((c = choose("DOCTOR MENU (0 = Logout)", "Find Patients", "My Appointments",
                "Medical Records", "Prescriptions", "Change Password")) != 0) {
            switch (c) {
                case 1 -> viewPatients();
                case 2 -> attempt(() -> show(hospital.appointments.all().stream()
                        .filter(a -> a.getDoctorId().equals(user.getStaffId())).toList()));
                case 3 -> manageRecords();
                case 4 -> managePrescriptions();
                default -> changePassword();
            }
        }
    }
}
