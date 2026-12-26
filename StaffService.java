package service;

import dao.*;
import java.util.*;
import model.*;

public class StaffService {
    private final StaffFileDAO staff;
    private final AppointmentFileDAO appointments;
    private final MedicalRecordFileDAO records;
    private final UserFileDAO users;

    public StaffService(StaffFileDAO staff, AppointmentFileDAO appointments,
                        MedicalRecordFileDAO records, UserFileDAO users) {
        this.staff = staff;
        this.appointments = appointments;
        this.records = records;
        this.users = users;
    }

    public Doctor addDoctor(String name, String phone, String department, String salary, String specialization) {
        Doctor d = new Doctor(staff.nextDoctorId(), Validator.text(name, "Name"), Validator.phone(phone),
                Validator.text(department, "Department"), Validator.money(salary),
                Validator.text(specialization, "Specialization"));
        staff.add(d);
        return d;
    }

    public Nurse addNurse(String name, String phone, String department, String salary) {
        Nurse n = new Nurse(staff.nextNurseId(), Validator.text(name, "Name"), Validator.phone(phone),
                Validator.text(department, "Department"), Validator.money(salary));
        staff.add(n);
        return n;
    }

    public List<Staff> all() {
        List<Staff> everyone = new ArrayList<>(staff.doctors());
        everyone.addAll(staff.nurses());
        return everyone;
    }

    public List<Doctor> doctors() { return staff.doctors(); }

    public Staff get(String id) {
        return all().stream().filter(s -> s.getStaffId().equalsIgnoreCase(id.trim())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Staff member not found: " + id));
    }

    public Doctor getDoctor(String id) {
        if (get(id) instanceof Doctor d) return d;
        throw new IllegalArgumentException(id + " is not a doctor.");
    }

    public void updateContact(String id, String name, String phone) {
        Staff s = get(id);
        s.setFullName(Validator.text(name, "Name"));
        s.setPhoneNumber(Validator.phone(phone));
        staff.update(s);
    }

    public void delete(String id) {
        String sid = get(id).getStaffId();
        boolean used = appointments.findAll().stream().anyMatch(a -> a.getDoctorId().equals(sid))
                || records.records().stream().anyMatch(r -> r.getDoctorId().equals(sid))
                || records.prescriptions().stream().anyMatch(r -> r.getDoctorId().equals(sid))
                || users.findAll().stream().anyMatch(u -> u.getStaffId().equals(sid));
        if (used) throw new IllegalArgumentException("Cannot delete: this staff member has linked records.");
        staff.delete(sid);
    }
}
