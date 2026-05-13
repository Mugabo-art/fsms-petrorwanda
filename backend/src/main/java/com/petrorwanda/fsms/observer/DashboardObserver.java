package com.petrorwanda.fsms.observer;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DashboardObserver — Concrete Observer #3.
 *
 * <p>Updates the dashboard with a visual low-stock warning badge.
 * In the Swing UI, the DashboardPanel registers itself as this observer
 * so it can refresh its display when a low-stock event occurs.
 */
public class DashboardObserver implements StockObserver {

    private static final Logger LOGGER =
            Logger.getLogger(DashboardObserver.class.getName());

    // Callback interface — allows the Swing panel to update itself without
    // the observer needing to know any Swing implementation details
    private final DashboardCallback callback;

    /**
     * Functional interface for dashboard UI updates.
     * Decouples this observer from Swing-specific code.
     */
    @FunctionalInterface
    public interface DashboardCallback {
        void onLowStock(String fuelName, double currentStock);
    }

    public DashboardObserver(DashboardCallback callback) {
        this.callback = callback;
    }

    @Override
    public void update(String fuelName, double currentStock, double reorderLevel) {
        LOGGER.log(Level.WARNING,
            "[DASHBOARD] Low-stock badge triggered for {0}: {1}L remaining.",
            new Object[]{fuelName, currentStock});

        // Notify the UI via the callback — keeps observer decoupled from Swing
        if (callback != null) {
            callback.onLowStock(fuelName, currentStock);
        }
    }
}
