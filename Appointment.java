package model;

public class Appointment {
    private final String id, patientId, doctorId;
    private String date, time, status;

    public Appointment(String id, String patientId, String doctorId, String date, String time, String status) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        this.time = time;
        this.status = status;
    }

    public String getId() { return id; }
    public String getPatientId() { return patientId; }
    public String getDoctorId() { return doctorId; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public boolean isBooked() { return status.equals("BOOKED"); }
    public void reschedule(String date, String time) { this.date = date; this.time = time; }
    public void cancel() { status = "CANCELLED"; }

    public String toLine() { return String.join("|", id, patientId, doctorId, date, time, status); }

    public static Appointment fromLine(String[] f) {
        return new Appointment(f[0], f[1], f[2], f[3], f[4], f[5]);
    }

    @Override
    public String toString() {
        return id + " | " + patientId + " with " + doctorId + " | " + date + " " + time + " | " + status;
    }
}
