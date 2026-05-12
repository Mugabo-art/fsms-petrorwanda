package com.petrorwanda.fsms.observer;

/**
 * StockObserver — Observer Pattern interface.
 *
 * <p>Any class that wants to react to low-stock events must implement
 * this interface. The FuelService (Subject) calls update() on every
 * registered observer when stock drops to or below the reorder level.
 *
 * <p>Design Pattern: Observer (Behavioural)
 * SOLID — Open/Closed: new notification channels (SMS, email) can be
 * added by creating a new class that implements this interface, without
 * modifying FuelService at all.
 */
public interface StockObserver {

    /**
     * Called by the Subject (FuelService) when a low-stock event occurs.
     *
     * @param fuelName     the name of the fuel with low stock
     * @param currentStock remaining stock in litres
     * @param reorderLevel the configured reorder threshold in litres
     */
    void update(String fuelName, double currentStock, double reorderLevel);
}
