package dao;

import java.util.List;
import model.*;

public class StaffFileDAO {
    private final FileHandler files;

    public StaffFileDAO(FileHandler files) { this.files = files; }

    private String fileFor(String id) { return id.startsWith("DOC") ? "doctors.txt" : "nurses.txt"; }

    public List<Doctor> doctors() { return files.load("doctors.txt", 6, Doctor::fromLine); }
    public List<Nurse> nurses() { return files.load("nurses.txt", 5, Nurse::fromLine); }
    public String nextDoctorId() { return files.nextId("doctors.txt", "DOC"); }
    public String nextNurseId() { return files.nextId("nurses.txt", "NUR"); }
    public void add(Staff s) { files.append(fileFor(s.getStaffId()), s.toLine()); }
    public void update(Staff s) { files.replace(fileFor(s.getStaffId()), s.getStaffId(), s.toLine()); }
    public void delete(String id) { files.replace(fileFor(id), id, null); }
}
