package com.petrorwanda.fsms.observer;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * SupplierOrderObserver — Concrete Observer #2.
 *
 * <p>Simulates automatically raising a purchase order to the supplier
 * when stock drops below the reorder level. In production this would
 * call the supplier's API or send an automated email.
 */
public class SupplierOrderObserver implements StockObserver {

    private static final Logger LOGGER =
            Logger.getLogger(SupplierOrderObserver.class.getName());

    // Standard restock quantity ordered from supplier — named constant, never hard-coded
    private static final double STANDARD_RESTOCK_LITERS = 1000.0;

    @Override
    public void update(String fuelName, double currentStock, double reorderLevel) {
        // WARNING level — an automated action is being triggered
        LOGGER.log(Level.WARNING,
            "[SUPPLIER ORDER] Auto-ordering {0}L of {1} from KivuPetro Ltd. "
            + "Current stock: {2}L.",
            new Object[]{STANDARD_RESTOCK_LITERS, fuelName, currentStock});
    }
}
