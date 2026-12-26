package model;

public class User {
    private final String username, role, staffId;
    private String passwordHash;
    private boolean active;

    public User(String username, String passwordHash, String role, boolean active, String staffId) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = active;
        this.staffId = staffId;
    }

    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getRole() { return role; }
    public String getStaffId() { return staffId; }
    public boolean isActive() { return active; }
    public void setPasswordHash(String hash) { passwordHash = hash; }
    public void setActive(boolean active) { this.active = active; }

    public String toLine() {
        return String.join("|", username, passwordHash, role, active ? "ACTIVE" : "DISABLED", staffId);
    }

    public static User fromLine(String[] f) {
        return new User(f[0], f[1], f[2], f[3].equals("ACTIVE"), f[4]);
    }

    @Override
    public String toString() {
        return username + " | " + role + " | " + (active ? "ACTIVE" : "DISABLED") + " | " + staffId;
    }
}
