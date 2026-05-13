package com.petrorwanda.fsms.model;

/**
 * Supplier — domain model for PetroRwanda's fuel suppliers.
 */
public class Supplier {

    private int id;
    private String companyName;
    private String contactPerson;
    private String phone;
    private String fuelTypes;

    public Supplier() {}

    public Supplier(String companyName, String contactPerson,
                    String phone, String fuelTypes) {
        this.companyName   = companyName;
        this.contactPerson = contactPerson;
        this.phone         = phone;
        this.fuelTypes     = fuelTypes;
    }

    // ── Getters and Setters ──────────────────────────────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getFuelTypes() { return fuelTypes; }
    public void setFuelTypes(String fuelTypes) { this.fuelTypes = fuelTypes; }

    @Override
    public String toString() {
        return String.format("Supplier{id=%d, company='%s'}", id, companyName);
    }
}
