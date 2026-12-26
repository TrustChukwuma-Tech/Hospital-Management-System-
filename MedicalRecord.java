package model;

public class MedicalRecord {
    private final String id, patientId, doctorId, symptoms, diagnosis, treatment, date;

    public MedicalRecord(String id, String patientId, String doctorId, String symptoms,
                         String diagnosis, String treatment, String date) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.symptoms = symptoms;
        this.diagnosis = diagnosis;
        this.treatment = treatment;
        this.date = date;
    }

    public String getId() { return id; }
    public String getPatientId() { return patientId; }
    public String getDoctorId() { return doctorId; }

    public String toLine() {
        return String.join("|", id, patientId, doctorId, symptoms, diagnosis, treatment, date);
    }

    public static MedicalRecord fromLine(String[] f) {
        return new MedicalRecord(f[0], f[1], f[2], f[3], f[4], f[5], f[6]);
    }

    @Override
    public String toString() {
        return id + " | " + date + " | " + doctorId + "\n   Symptoms: " + symptoms
                + "\n   Diagnosis: " + diagnosis + "\n   Treatment: " + treatment;
    }
}
