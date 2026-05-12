package com.petrorwanda.fsms.model;

/**
 * Fuel — domain model representing a fuel product at PetroRwanda.
 *
 * <p>SOLID — Single Responsibility: this class ONLY holds fuel data.
 * No business logic or database access here.
 */
public class Fuel {

    // Minimum allowed price — enforced in FuelService, declared here as a constant
    public static final double MIN_PRICE_RWF = 0.0;

    private int id;
    private String name;
    private String fuelType;
    private double pricePerLiter;
    private double stockLiters;
    private double reorderLevel;

    /** No-arg constructor required for JDBC result set mapping. */
    public Fuel() {}

    public Fuel(String name, String fuelType, double pricePerLiter,
                double stockLiters, double reorderLevel) {
        this.name = name;
        this.fuelType = fuelType;
        this.pricePerLiter = pricePerLiter;
        this.stockLiters = stockLiters;
        this.reorderLevel = reorderLevel;
    }

    /** Returns true when current stock is at or below the reorder threshold. */
    public boolean isLowStock() {
        return stockLiters <= reorderLevel;
    }

    // ── Getters and Setters ──────────────────────────────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }

    public double getPricePerLiter() { return pricePerLiter; }
    public void setPricePerLiter(double pricePerLiter) { this.pricePerLiter = pricePerLiter; }

    public double getStockLiters() { return stockLiters; }
    public void setStockLiters(double stockLiters) { this.stockLiters = stockLiters; }

    public double getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(double reorderLevel) { this.reorderLevel = reorderLevel; }

    @Override
    public String toString() {
        return String.format("Fuel{id=%d, name='%s', stock=%.1fL}", id, name, stockLiters);
    }
}
