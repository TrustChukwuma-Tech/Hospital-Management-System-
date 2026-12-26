package service;

import dao.AppointmentFileDAO;
import java.time.*;
import java.util.List;
import model.*;

/** Appointments are 30-minute slots, starting on the hour or half hour. */
public class AppointmentService {
    private final AppointmentFileDAO appointments;
    private final PatientService patients;
    private final StaffService staff;

    public AppointmentService(AppointmentFileDAO appointments, PatientService patients, StaffService staff) {
        this.appointments = appointments;
        this.patients = patients;
        this.staff = staff;
    }

    public Appointment book(String patientId, String doctorId, String date, String time) {
        String pid = patients.get(patientId).getPersonId();
        String did = staff.getDoctor(doctorId).getStaffId();
        String[] slot = slot(date, time);
        checkFree(pid, did, slot, null);
        Appointment a = new Appointment(appointments.nextId(), pid, did, slot[0], slot[1], "BOOKED");
        appointments.add(a);
        return a;
    }

    public List<Doctor> availableDoctors(String date, String time) {
        String[] slot = slot(date, time);
        return staff.doctors().stream()
                .filter(d -> appointments.findAll().stream().noneMatch(a -> a.isBooked()
                        && a.getDoctorId().equals(d.getStaffId())
                        && a.getDate().equals(slot[0]) && a.getTime().equals(slot[1])))
                .toList();
    }

    public void reschedule(String id, String date, String time) {
        Appointment a = getBooked(id);
        String[] slot = slot(date, time);
        checkFree(a.getPatientId(), a.getDoctorId(), slot, a.getId());
        a.reschedule(slot[0], slot[1]);
        appointments.update(a);
    }

    public void cancel(String id) {
        Appointment a = getBooked(id);
        a.cancel();
        appointments.update(a);
    }

    public List<Appointment> all() { return appointments.findAll(); }

    public List<Appointment> forPatient(String patientId) {
        String pid = patients.get(patientId).getPersonId();
        return all().stream().filter(a -> a.getPatientId().equals(pid)).toList();
    }

    private Appointment getBooked(String id) {
        return all().stream().filter(a -> a.getId().equalsIgnoreCase(id.trim()) && a.isBooked()).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No active appointment with ID " + id));
    }

    private String[] slot(String date, String time) {
        LocalDate d = Validator.date(date);
        LocalTime t = Validator.time(time);
        if (t.getMinute() % 30 != 0 || t.getSecond() != 0 || t.getNano() != 0) {
            throw new IllegalArgumentException("Use 30-minute slots, for example 09:00 or 09:30.");
        }
        if (LocalDateTime.of(d, t).isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Appointment cannot be in the past.");
        }
        return new String[] { d.toString(), t.toString() };
    }

    private void checkFree(String pid, String did, String[] slot, String ignoreId) {
        for (Appointment a : all()) {
            if (!a.isBooked() || a.getId().equals(ignoreId)) continue;
            if (!a.getDate().equals(slot[0]) || !a.getTime().equals(slot[1])) continue;
            if (a.getDoctorId().equals(did)) throw new IllegalArgumentException("That doctor is already booked then.");
            if (a.getPatientId().equals(pid)) throw new IllegalArgumentException("That patient is already booked then.");
        }
    }
}
