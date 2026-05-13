package com.petrorwanda.fsms.controller;

import com.petrorwanda.fsms.model.Sale;
import com.petrorwanda.fsms.service.SaleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * SaleController — REST API for recording and retrieving sales.
 */
@RestController
@RequestMapping("/api/sales")
public class SaleController {

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    @GetMapping
    public List<Sale> getAllSales() {
        return saleService.getAllSales();
    }

    @PostMapping
    public ResponseEntity<Boolean> recordSale(@RequestBody Map<String, Object> payload) {
        int fuelId = (int) payload.get("fuelId");
        int employeeId = (int) payload.get("employeeId");
        // Frontend sends 'quantityLiters' — map to local variable
        double quantity = ((Number) payload.get("quantityLiters")).doubleValue();
        String paymentMethod = (String) payload.get("paymentMethod");

        boolean success = saleService.recordSale(fuelId, employeeId, quantity, paymentMethod);
        return ResponseEntity.ok(success);
    }
}
