package com.petrorwanda.fsms.model;

/**
 * Sale — domain model representing a single fuel dispensing transaction.
 * totalAmount is always computed as quantityLiters × pricePerLiter
 * inside SaleService — never set manually by the UI.
 */
public class Sale {

    private int id;
    private int fuelId;
    private int employeeId;
    private double quantityLiters;
    private double totalAmount;
    private String paymentMethod;
    private String saleDate;

    // Joined fields — populated by SaleRepository for display purposes
    private String fuelName;
    private String employeeName;

    public Sale() {}

    public Sale(int fuelId, int employeeId, double quantityLiters,
                double totalAmount, String paymentMethod) {
        this.fuelId        = fuelId;
        this.employeeId    = employeeId;
        this.quantityLiters = quantityLiters;
        this.totalAmount   = totalAmount;
        this.paymentMethod = paymentMethod;
    }

    // ── Getters and Setters ──────────────────────────────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getFuelId() { return fuelId; }
    public void setFuelId(int fuelId) { this.fuelId = fuelId; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public double getQuantityLiters() { return quantityLiters; }
    public void setQuantityLiters(double quantityLiters) { this.quantityLiters = quantityLiters; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getSaleDate() { return saleDate; }
    public void setSaleDate(String saleDate) { this.saleDate = saleDate; }

    public String getFuelName() { return fuelName; }
    public void setFuelName(String fuelName) { this.fuelName = fuelName; }

    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }

    @Override
    public String toString() {
        return String.format("Sale{id=%d, fuel='%s', qty=%.1fL, amount=%.0f RWF}",
                id, fuelName, quantityLiters, totalAmount);
    }
}
