package com.petrorwanda.fsms.service;

import com.petrorwanda.fsms.model.Fuel;
import com.petrorwanda.fsms.model.Sale;
import com.petrorwanda.fsms.repository.FuelRepository;
import com.petrorwanda.fsms.repository.SaleRepository;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.stereotype.Service;

/**
 * SaleService — Business logic for recording and retrieving sales.
 */
@Service
public class SaleService {

    private static final Logger LOGGER = Logger.getLogger(SaleService.class.getName());

    private final SaleRepository saleRepository;
    private final FuelRepository fuelRepository;
    private final FuelService fuelService;

    public SaleService(SaleRepository saleRepository,
                       FuelRepository fuelRepository,
                       FuelService fuelService) {
        this.saleRepository = saleRepository;
        this.fuelRepository = fuelRepository;
        this.fuelService    = fuelService;
    }

    /**
     * Records a complete sale transaction.
     *
     * <p>Steps:
     * 1. Fetch the current fuel price.
     * 2. Compute totalAmount = quantity × pricePerLiter.
     * 3. Deduct stock via FuelService (which triggers Observer if low stock).
     * 4. Persist the Sale record.
     *
     * @param fuelId         the ID of the fuel being sold
     * @param employeeId     the ID of the employee processing the sale
     * @param quantityLiters the volume dispensed in litres
     * @param paymentMethod  the customer's payment method (Cash, MoMo, Card)
     * @return true if the sale was recorded successfully
     */
    public boolean recordSale(int fuelId, int employeeId,
                              double quantityLiters, String paymentMethod) {
        // Fetch current fuel price — never trust the UI to pass the price
        Fuel fuel = fuelRepository.findById(fuelId);
        if (fuel == null) {
            LOGGER.log(Level.SEVERE, "Sale failed: fuel id={0} does not exist.", fuelId);
            return false;
        }

        // Compute the bill — price is fetched from DB, not passed by the UI
        double totalAmount = quantityLiters * fuel.getPricePerLiter();

        // Deduct stock — this is where the Observer Pattern fires if stock is low
        fuelService.deductStock(fuelId, quantityLiters);

        // Persist the sale record
        Sale sale = new Sale(fuelId, employeeId, quantityLiters, totalAmount, paymentMethod);
        boolean saved = saleRepository.save(sale);

        if (saved) {
            LOGGER.log(Level.INFO,
                "Sale recorded: {0}L of '{1}' for {2} RWF via {3}",
                new Object[]{quantityLiters, fuel.getName(), totalAmount, paymentMethod});
        }
        return saved;
    }

    /** Returns all sales, most recent first. */
    public List<Sale> getAllSales() {
        return saleRepository.findAll();
    }

    /** Returns revenue summary grouped by payment method. */
    public List<String[]> getRevenueByPaymentMethod() {
        return saleRepository.getRevenueByPaymentMethod();
    }
}
