package com.petrorwanda.fsms.model;

/**
 * Employee — domain model for PetroRwanda staff.
 * Supports soft-delete: isActive=false instead of hard-deleting rows,
 * preserving referential integrity with the sales table.
 */
public class Employee {

    private int id;
    private String firstName;
    private String lastName;
    private String role;
    private double salary;
    private boolean isActive;

    public Employee() {}

    public Employee(String firstName, String lastName, String role, double salary) {
        this.firstName = firstName;
        this.lastName  = lastName;
        this.role      = role;
        this.salary    = salary;
        this.isActive  = true;
    }

    /** Returns the full display name for use in UI components. */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    // ── Getters and Setters ──────────────────────────────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    @Override
    public String toString() {
        return String.format("Employee{id=%d, name='%s %s', role='%s'}",
                id, firstName, lastName, role);
    }
}
