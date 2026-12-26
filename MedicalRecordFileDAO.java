package dao;

import java.util.List;
import model.*;

public class MedicalRecordFileDAO {
    private final FileHandler files;

    public MedicalRecordFileDAO(FileHandler files) { this.files = files; }

    public List<MedicalRecord> records() { return files.load("medical_records.txt", 7, MedicalRecord::fromLine); }
    public List<Prescription> prescriptions() { return files.load("prescriptions.txt", 5, Prescription::fromLine); }
    public String nextRecordId() { return files.nextId("medical_records.txt", "REC"); }
    public String nextPrescriptionId() { return files.nextId("prescriptions.txt", "PRE"); }
    public void add(MedicalRecord r) { files.append("medical_records.txt", r.toLine()); }
    public void add(Prescription p) { files.append("prescriptions.txt", p.toLine()); }
}
