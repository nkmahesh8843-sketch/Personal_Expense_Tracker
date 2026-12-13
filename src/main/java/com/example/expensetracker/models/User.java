package com.example.expensetracker.models;

/**
 * ENCAPSULATION: all fields are private; the outside world uses public getters/setters.
 * CONSTRUCTORS: three overloaded constructors for different situations.
 */
public class User {
    private int id;
    private String fullName;
    private String email;
    private String passwordHash;
    private String createdAt;

    public User() { }

    /** Used when registering (id and createdAt are created by the database layer). */
    public User(String fullName, String email, String passwordHash) {
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    /** Used when reading a full row from the database. */
    public User(int id, String fullName, String email, String passwordHash, String createdAt) {
        this(fullName, email, passwordHash); // constructor chaining
        this.id = id;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }

    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }

    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }

    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getCreatedAt() { return createdAt; }

    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getFirstName() {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "";
        }
        return fullName.trim().split("\\s+")[0];
    }

    public String getInitial() {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "?";
        }
        return fullName.trim().substring(0, 1).toUpperCase();
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", name=" + fullName + ", email=" + email + "}";
    }
}
