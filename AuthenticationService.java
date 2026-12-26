package service;

import dao.UserFileDAO;
import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import model.User;

/** Passwords are never saved. Only a salted hash is stored, as salt:hash. */
public class AuthenticationService {
    private final UserFileDAO users;
    private final StaffService staff;

    public AuthenticationService(UserFileDAO users, StaffService staff) {
        this.users = users;
        this.staff = staff;
    }

    public boolean noUsersYet() { return users.isEmpty(); }

    public User createUser(String username, String password, String role, String staffId) {
        String name = Validator.text(username, "Username").toLowerCase();
        if (users.findAll().stream().anyMatch(u -> u.getUsername().equals(name))) {
            throw new IllegalArgumentException("Username already exists.");
        }
        if (!List.of("ADMIN", "RECEPTIONIST", "DOCTOR").contains(role)) {
            throw new IllegalArgumentException("Role must be ADMIN, RECEPTIONIST or DOCTOR.");
        }
        String linked = role.equals("DOCTOR") ? staff.getDoctor(staffId).getStaffId() : "-";
        User user = new User(name, newHash(password), role, true, linked);
        users.add(user);
        return user;
    }

    /** Returns the user, or null if the login details are wrong or the account is disabled. */
    public User login(String username, String password) {
        for (User u : users.findAll()) {
            if (u.getUsername().equalsIgnoreCase(username.trim()) && u.isActive()
                    && matches(password, u.getPasswordHash())) {
                return u;
            }
        }
        return null;
    }

    public void changePassword(User user, String oldPassword, String newPassword) {
        if (!matches(oldPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is wrong.");
        }
        user.setPasswordHash(newHash(newPassword));
        users.update(user);
    }

    public void setActive(String username, boolean active, User actingAdmin) {
        User user = users.findAll().stream().filter(u -> u.getUsername().equalsIgnoreCase(username.trim()))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("User not found."));
        if (!active && user.getUsername().equals(actingAdmin.getUsername())) {
            throw new IllegalArgumentException("You cannot disable your own account.");
        }
        user.setActive(active);
        users.update(user);
    }

    public List<User> allUsers() { return users.findAll(); }

    private String newHash(String password) {
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters.");
        }
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash(password, salt));
    }

    private boolean matches(String password, String stored) {
        String[] parts = stored.split(":");
        if (parts.length != 2 || password.isEmpty()) return false;
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        return MessageDigest.isEqual(hash(password, salt), Base64.getDecoder().decode(parts[1]));
    }

    private byte[] hash(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 120_000, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException(e);
        }
    }
}
