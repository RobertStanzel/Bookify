package ro.bookify.model;

import org.mindrot.jbcrypt.BCrypt;

public class User {
    private long id;
    private String name;
    private String email;
    private String passwordHash;
    private Role role;

    public User(long id, String name, String email, String password, Role role) {
        validateInputs(name, email, password, role);
        this.id = id;
        this.name = name;
        this.email = email;
        this.passwordHash = hashPassword(password);
        this.role = role;
    }

    public User(long id, String name, String email, String passwordHash, Role role, boolean isHashed) {
        validateInputs(name, email, role);
        this.id = id;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    private void validateInputs(String name, String email, Role role) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        if (role == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }
    }

    private void validateInputs(String name, String email, String password, Role role) {
        validateInputs(name, email, role);
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }
    }

    private String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    public boolean checkPassword(String password) {
        return BCrypt.checkpw(password, this.passwordHash);
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Name cannot be empty");
        this.name = name;
    }

    public void setEmail(String email) {
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) throw new IllegalArgumentException("Invalid email format");
        this.email = email;
    }

    public void setRole(Role role) {
        if (role == null) throw new IllegalArgumentException("Role cannot be null");
        this.role = role;
    }

    public void setPassword(String password) {
        if (password == null || password.length() < 6) throw new IllegalArgumentException("Password must be at least 6 characters");
        this.passwordHash = hashPassword(password);
    }

    @Override
    public String toString() {
        return "[" + id + "] " + name + " (" + email + ", " + role + ")";
    }
}
