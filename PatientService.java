package service;

import dao.*;
import java.time.LocalDate;
import java.util.List;
import model.Patient;

public class PatientService {
    private final PatientFileDAO patients;
    private final AppointmentFileDAO appointments;
    private final MedicalRecordFileDAO records;
    private final BillingFileDAO billing;

    public PatientService(PatientFileDAO patients, AppointmentFileDAO appointments,
                          MedicalRecordFileDAO records, BillingFileDAO billing) {
        this.patients = patients;
        this.appointments = appointments;
        this.records = records;
        this.billing = billing;
    }

    public Patient register(String name, String gender, String dob, String phone, String address) {
        Patient p = new Patient(patients.nextId(), name, gender, dob, phone, address);
        add(p);
        return p;
    }

    public void add(Patient p) {
        check(p);
        for (Patient other : patients.findAll()) {
            if (other.getPersonId().equalsIgnoreCase(p.getPersonId())) {
                throw new IllegalArgumentException("Patient ID already exists.");
            }
            if (other.getFullName().equalsIgnoreCase(p.getFullName().trim())
                    && other.getDateOfBirth().equals(p.getDateOfBirth())
                    && other.getPhoneNumber().equals(p.getPhoneNumber())) {
                throw new IllegalArgumentException("This patient is already registered as " + other.getPersonId());
            }
        }
        patients.add(p);
    }

    private void check(Patient p) {
        Validator.text(p.getFullName(), "Name");
        if (!p.getGender().equals("Male") && !p.getGender().equals("Female")) {
            throw new IllegalArgumentException("Gender must be Male or Female.");
        }
        if (Validator.date(p.getDateOfBirth()).isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date of birth cannot be in the future.");
        }
        Validator.phone(p.getPhoneNumber());
        Validator.text(p.getAddress(), "Address");
    }

    public Patient get(String id) {
        return patients.findAll().stream()
                .filter(p -> p.getPersonId().equalsIgnoreCase(id.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Patient not found: " + id));
    }

    public List<Patient> searchByName(String name) {
        String wanted = name.trim().toLowerCase();
        return patients.findAll().stream().filter(p -> p.getFullName().toLowerCase().contains(wanted)).toList();
    }

    public List<Patient> all() { return patients.findAll(); }

    public void update(Patient p) {
        check(p);
        patients.update(p);
    }

    public void delete(String id) {
        String pid = get(id).getPersonId();
        boolean used = appointments.findAll().stream().anyMatch(a -> a.getPatientId().equals(pid))
                || records.records().stream().anyMatch(r -> r.getPatientId().equals(pid))
                || records.prescriptions().stream().anyMatch(r -> r.getPatientId().equals(pid))
                || billing.bills().stream().anyMatch(b -> b.getPatientId().equals(pid));
        if (used) throw new IllegalArgumentException("Cannot delete: this patient has other records.");
        patients.delete(pid);
    }
}
