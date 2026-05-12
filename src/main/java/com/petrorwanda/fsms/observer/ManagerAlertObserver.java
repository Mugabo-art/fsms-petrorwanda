package com.petrorwanda.fsms.observer;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * ManagerAlertObserver — Concrete Observer #1.
 *
 * <p>Logs a SEVERE alert when fuel stock drops below the reorder level,
 * simulating an alert that would be sent to the station manager.
 *
 * <p>In a production system this would send an SMS or email.
 * The Observer pattern lets us add this without touching FuelService.
 */
public class ManagerAlertObserver implements StockObserver {

    private static final Logger LOGGER =
            Logger.getLogger(ManagerAlertObserver.class.getName());

    @Override
    public void update(String fuelName, double currentStock, double reorderLevel) {
        // SEVERE level — this is a critical operational event requiring human action
        LOGGER.log(Level.SEVERE,
            "[MANAGER ALERT] {0} stock critically low: {1}L remaining "
            + "(reorder level: {2}L). Immediate action required!",
            new Object[]{fuelName, currentStock, reorderLevel});
    }
}
