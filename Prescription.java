package model;

public class Prescription {
    private final String id, patientId, doctorId, medication, dosage;

    public Prescription(String id, String patientId, String doctorId, String medication, String dosage) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.medication = medication;
        this.dosage = dosage;
    }

    public String getPatientId() { return patientId; }
    public String getDoctorId() { return doctorId; }

    public String toLine() { return String.join("|", id, patientId, doctorId, medication, dosage); }

    public static Prescription fromLine(String[] f) {
        return new Prescription(f[0], f[1], f[2], f[3], f[4]);
    }

    @Override
    public String toString() {
        return id + " | " + patientId + " | " + medication + " | " + dosage + " | by " + doctorId;
    }
}
