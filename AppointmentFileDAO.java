package dao;

import java.util.List;
import model.Appointment;

public class AppointmentFileDAO {
    private static final String FILE = "appointments.txt";
    private final FileHandler files;

    public AppointmentFileDAO(FileHandler files) { this.files = files; }

    public List<Appointment> findAll() { return files.load(FILE, 6, Appointment::fromLine); }
    public String nextId() { return files.nextId(FILE, "APT"); }
    public void add(Appointment a) { files.append(FILE, a.toLine()); }
    public void update(Appointment a) { files.replace(FILE, a.getId(), a.toLine()); }
}
