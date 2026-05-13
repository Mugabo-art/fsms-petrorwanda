package com.petrorwanda.fsms.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * DashboardObserver — Concrete Observer #3.
 *
 * <p>Captures low-stock events so the REST API can expose them to the
 * React dashboard. The frontend polls {@code GET /api/fuels/low-stock}
 * which reads directly from the database, but this observer also
 * maintains an in-memory alert log for the current session.
 *
 * <p>Design Pattern: Observer (Behavioural)
 * Adding this observer to FuelService requires zero changes to FuelService itself.
 */
public class DashboardObserver implements StockObserver {

    private static final Logger LOGGER =
            Logger.getLogger(DashboardObserver.class.getName());

    /** In-memory log of low-stock alerts raised during this session. */
    private final List<String> alertLog = new ArrayList<>();

    @Override
    public void update(String fuelName, double currentStock, double reorderLevel) {
        String alert = String.format(
            "[DASHBOARD ALERT] %s: %.1fL remaining (reorder level: %.1fL)",
            fuelName, currentStock, reorderLevel);

        alertLog.add(alert);

        LOGGER.log(Level.WARNING,
            "[DASHBOARD] Low-stock alert recorded for {0}: {1}L remaining.",
            new Object[]{fuelName, currentStock});
    }

    /**
     * Returns an unmodifiable view of all alerts raised this session.
     * Can be exposed via a REST endpoint for the dashboard to consume.
     */
    public List<String> getAlertLog() {
        return Collections.unmodifiableList(alertLog);
    }

    /** Clears the in-memory alert log. */
    public void clearAlerts() {
        alertLog.clear();
    }
}
