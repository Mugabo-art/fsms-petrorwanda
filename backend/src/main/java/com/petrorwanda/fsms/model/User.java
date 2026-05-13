package com.petrorwanda.fsms.model;

/**
 * User — Model for system authentication and authorization.
 * Links to the 'users' table in the database.
 */
public class User {
    private int id;
    private String username;
    private String password; // Note: In a real system, this would be hashed
    private String role;     // e.g., 'MANAGER', 'EMPLOYEE'

    public User() {}

    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
