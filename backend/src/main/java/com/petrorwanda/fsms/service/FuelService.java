package com.petrorwanda.fsms.service;

import com.petrorwanda.fsms.model.Fuel;
import com.petrorwanda.fsms.observer.DashboardObserver;
import com.petrorwanda.fsms.observer.ManagerAlertObserver;
import com.petrorwanda.fsms.observer.StockObserver;
import com.petrorwanda.fsms.observer.StockSubject;
import com.petrorwanda.fsms.observer.SupplierOrderObserver;
import com.petrorwanda.fsms.repository.FuelRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.stereotype.Service;

/**
 * FuelService — Business logic layer for fuel management.
 */
@Service
public class FuelService implements StockSubject {

    private static final Logger LOGGER =
            Logger.getLogger(FuelService.class.getName());

    // Minimum stock that can be dispensed in a single transaction (litres)
    private static final double MIN_DISPENSE_LITERS = 0.1;

    private final FuelRepository fuelRepository;

    // The observer list — this is what makes FuelService the "Subject"
    private final List<StockObserver> observers = new ArrayList<>();

    public FuelService(FuelRepository fuelRepository) {
        this.fuelRepository = fuelRepository;

        // Register all three concrete observers at startup.
        // FuelService only knows about the StockObserver interface —
        // this is the Open/Closed principle in action.
        registerObserver(new ManagerAlertObserver());
        registerObserver(new SupplierOrderObserver());
        registerObserver(new DashboardObserver());
    }

    // ── Observer Pattern Methods ─────────────────────────────────────────────

    @Override
    public void registerObserver(StockObserver observer) {
        observers.add(observer);
        LOGGER.log(Level.INFO, "Observer registered: {0}",
                observer.getClass().getSimpleName());
    }

    @Override
    public void removeObserver(StockObserver observer) {
        observers.remove(observer);
        LOGGER.log(Level.INFO, "Observer removed: {0}",
                observer.getClass().getSimpleName());
    }

    /**
     * Broadcasts a low-stock event to ALL registered observers.
     * Each observer reacts independently — FuelService does not care
     * what they do with the notification.
     */
    @Override
    public void notifyObservers(String fuelName, double currentStock, double reorderLevel) {
        LOGGER.log(Level.WARNING,
            "Low-stock event fired for '{0}'. Notifying {1} observer(s).",
            new Object[]{fuelName, observers.size()});

        for (StockObserver observer : observers) {
            observer.update(fuelName, currentStock, reorderLevel);
        }
    }

    // ── Business Logic Methods ───────────────────────────────────────────────

    /** Returns all fuels. */
    public List<Fuel> getAllFuels() {
        return fuelRepository.findAll();
    }

    /** Returns a single fuel by ID, or null if not found. */
    public Fuel getFuelById(int id) {
        return fuelRepository.findById(id);
    }

    /**
     * Saves a new fuel product after validating business rules.
     *
     * @param fuel the new fuel to persist
     * @return true if saved successfully
     * @throws IllegalArgumentException if validation fails
     */
    public boolean addFuel(Fuel fuel) {
        validateFuel(fuel);
        boolean saved = fuelRepository.save(fuel);
        if (saved) {
            LOGGER.log(Level.INFO, "New fuel added: {0}", fuel.getName());
        }
        return saved;
    }

    /**
     * Updates an existing fuel product.
     *
     * @param fuel the fuel with updated values (must have valid id)
     * @return true if updated successfully
     */
    public boolean updateFuel(Fuel fuel) {
        validateFuel(fuel);
        boolean updated = fuelRepository.update(fuel);
        if (updated) {
            // After any update, check if the new stock level requires notification
            checkAndNotifyLowStock(fuel);
        }
        return updated;
    }

    /** Deletes a fuel by ID. */
    public boolean deleteFuel(int id) {
        return fuelRepository.delete(id);
    }

    /**
     * Deducts the sold quantity from fuel stock and triggers Observer
     * notifications if the remaining stock is at or below the reorder level.
     *
     * <p>This is the core business method where the Observer Pattern activates.
     *
     * @param fuelId        the ID of the fuel being sold
     * @param quantityLiters the litres dispensed in this transaction
     * @return the updated Fuel object, or null if the operation failed
     * @throws IllegalArgumentException if insufficient stock exists
     */
    public Fuel deductStock(int fuelId, double quantityLiters) {
        Fuel fuel = fuelRepository.findById(fuelId);

        if (fuel == null) {
            LOGGER.log(Level.SEVERE, "Cannot deduct stock: fuel id={0} not found.", fuelId);
            throw new IllegalArgumentException("Fuel not found with id: " + fuelId);
        }

        if (quantityLiters < MIN_DISPENSE_LITERS) {
            throw new IllegalArgumentException(
                "Quantity must be at least " + MIN_DISPENSE_LITERS + " litres.");
        }

        if (fuel.getStockLiters() < quantityLiters) {
            throw new IllegalArgumentException(
                "Insufficient stock. Available: " + fuel.getStockLiters()
                + "L, Requested: " + quantityLiters + "L");
        }

        double newStock = fuel.getStockLiters() - quantityLiters;
        fuelRepository.updateStock(fuelId, newStock);
        fuel.setStockLiters(newStock);

        LOGGER.log(Level.INFO,
            "Stock deducted: {0}L from '{1}'. Remaining: {2}L",
            new Object[]{quantityLiters, fuel.getName(), newStock});

        // Observer Pattern trigger point:
        // If stock crossed the reorder threshold, notify all registered observers
        checkAndNotifyLowStock(fuel);

        return fuel;
    }

    /** Returns all fuels currently below their reorder level. */
    public List<Fuel> getLowStockFuels() {
        return fuelRepository.findLowStockFuels();
    }

    // ── Private Helper Methods ───────────────────────────────────────────────

    /**
     * Checks if the fuel's stock is at or below its reorder level,
     * and fires the observer notification chain if so.
     */
    private void checkAndNotifyLowStock(Fuel fuel) {
        if (fuel.isLowStock()) {
            notifyObservers(fuel.getName(), fuel.getStockLiters(), fuel.getReorderLevel());
        }
    }

    /**
     * Validates fuel data before save or update.
     * Centralising validation here enforces the rule in one place (DRY).
     */
    private void validateFuel(Fuel fuel) {
        if (fuel.getName() == null || fuel.getName().isBlank()) {
            throw new IllegalArgumentException("Fuel name cannot be empty.");
        }
        if (fuel.getPricePerLiter() <= Fuel.MIN_PRICE_RWF) {
            throw new IllegalArgumentException("Fuel price must be greater than zero.");
        }
        if (fuel.getStockLiters() < 0) {
            throw new IllegalArgumentException("Stock level cannot be negative.");
        }
    }
}
