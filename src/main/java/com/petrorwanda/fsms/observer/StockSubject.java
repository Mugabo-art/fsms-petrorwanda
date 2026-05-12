package com.petrorwanda.fsms.observer;

/**
 * StockSubject — Subject interface in the Observer Pattern.
 *
 * <p>Implemented by FuelService. Defines the three lifecycle methods
 * that any observable subject must provide: register, remove, notify.
 *
 * <p>FuelService does NOT know the concrete type of each observer —
 * it only knows about this interface. This is what makes the
 * coupling loose: adding a new observer never requires changing FuelService.
 */
public interface StockSubject {

    /**
     * Registers an observer to receive low-stock notifications.
     *
     * @param observer the observer to add
     */
    void registerObserver(StockObserver observer);

    /**
     * Removes a previously registered observer.
     *
     * @param observer the observer to remove
     */
    void removeObserver(StockObserver observer);

    /**
     * Notifies all registered observers of a low-stock event.
     *
     * @param fuelName     the fuel name with low stock
     * @param currentStock remaining stock in litres
     * @param reorderLevel the configured reorder threshold
     */
    void notifyObservers(String fuelName, double currentStock, double reorderLevel);
}
