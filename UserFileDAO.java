package dao;

import java.util.List;
import model.User;

public class UserFileDAO {
    private static final String FILE = "users.txt";
    private final FileHandler files;

    public UserFileDAO(FileHandler files) { this.files = files; }

    public List<User> findAll() { return files.load(FILE, 5, User::fromLine); }
    public boolean isEmpty() { return files.readLines(FILE).isEmpty(); }
    public void add(User u) { files.append(FILE, u.toLine()); }
    public void update(User u) { files.replace(FILE, u.getUsername(), u.toLine()); }
}
