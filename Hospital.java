package service;

import dao.*;

/** Creates every service once and connects them. */
public class Hospital {
    public final PatientService patients;
    public final StaffService staff;
    public final AppointmentService appointments;
    public final MedicalRecordService records;
    public final BillingService billing;
    public final AuthenticationService auth;

    public Hospital(String dataFolder) {
        FileHandler files = new FileHandler(dataFolder);
        PatientFileDAO patientDao = new PatientFileDAO(files);
        StaffFileDAO staffDao = new StaffFileDAO(files);
        AppointmentFileDAO appointmentDao = new AppointmentFileDAO(files);
        MedicalRecordFileDAO recordDao = new MedicalRecordFileDAO(files);
        BillingFileDAO billingDao = new BillingFileDAO(files);
        UserFileDAO userDao = new UserFileDAO(files);

        patients = new PatientService(patientDao, appointmentDao, recordDao, billingDao);
        staff = new StaffService(staffDao, appointmentDao, recordDao, userDao);
        appointments = new AppointmentService(appointmentDao, patients, staff);
        records = new MedicalRecordService(recordDao, patients, staff);
        billing = new BillingService(billingDao, patients);
        auth = new AuthenticationService(userDao, staff);
    }
}
