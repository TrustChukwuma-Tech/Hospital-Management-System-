package dao;

import java.util.List;
import model.Patient;

public class PatientFileDAO {
    private static final String FILE = "patients.txt";
    private final FileHandler files;

    public PatientFileDAO(FileHandler files) { this.files = files; }

    public List<Patient> findAll() { return files.load(FILE, 6, Patient::fromLine); }
    public String nextId() { return files.nextId(FILE, "PAT"); }
    public void add(Patient p) { files.append(FILE, p.toLine()); }
    public void update(Patient p) { files.replace(FILE, p.getPersonId(), p.toLine()); }
    public void delete(String id) { files.replace(FILE, id, null); }
}
