package service;

import dao.MedicalRecordFileDAO;
import java.time.LocalDate;
import java.util.List;
import model.*;

public class MedicalRecordService {
    private final MedicalRecordFileDAO dao;
    private final PatientService patients;
    private final StaffService staff;

    public MedicalRecordService(MedicalRecordFileDAO dao, PatientService patients, StaffService staff) {
        this.dao = dao;
        this.patients = patients;
        this.staff = staff;
    }

    public MedicalRecord addRecord(String patientId, String doctorId, String symptoms,
                                   String diagnosis, String treatment) {
        MedicalRecord r = new MedicalRecord(dao.nextRecordId(), patients.get(patientId).getPersonId(),
                staff.getDoctor(doctorId).getStaffId(), Validator.text(symptoms, "Symptoms"),
                Validator.text(diagnosis, "Diagnosis"), Validator.text(treatment, "Treatment"),
                LocalDate.now().toString());
        dao.add(r);
        return r;
    }

    public Prescription prescribe(String patientId, String doctorId, String medication, String dosage) {
        Prescription p = new Prescription(dao.nextPrescriptionId(), patients.get(patientId).getPersonId(),
                staff.getDoctor(doctorId).getStaffId(), Validator.text(medication, "Medication"),
                Validator.text(dosage, "Dosage"));
        dao.add(p);
        return p;
    }

    public List<MedicalRecord> history(String patientId) {
        String pid = patients.get(patientId).getPersonId();
        return dao.records().stream().filter(r -> r.getPatientId().equals(pid)).toList();
    }

    public List<Prescription> prescriptions(String patientId) {
        String pid = patients.get(patientId).getPersonId();
        return dao.prescriptions().stream().filter(r -> r.getPatientId().equals(pid)).toList();
    }
}
