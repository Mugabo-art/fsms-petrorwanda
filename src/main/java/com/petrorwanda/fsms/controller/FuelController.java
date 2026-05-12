package com.petrorwanda.fsms.controller;

import com.petrorwanda.fsms.model.Fuel;
import com.petrorwanda.fsms.service.FuelService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * FuelController — REST API for managing fuel inventory.
 */
@RestController
@RequestMapping("/api/fuels")
public class FuelController {

    private final FuelService fuelService;

    public FuelController(FuelService fuelService) {
        this.fuelService = fuelService;
    }

    @GetMapping
    public List<Fuel> getAllFuels() {
        return fuelService.getAllFuels();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Fuel> getFuelById(@PathVariable int id) {
        Fuel fuel = fuelService.getFuelById(id);
        return fuel != null ? ResponseEntity.ok(fuel) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<Boolean> addFuel(@RequestBody Fuel fuel) {
        return ResponseEntity.ok(fuelService.addFuel(fuel));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Boolean> updateFuel(@PathVariable int id, @RequestBody Fuel fuel) {
        fuel.setId(id);
        return ResponseEntity.ok(fuelService.updateFuel(fuel));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteFuel(@PathVariable int id) {
        return ResponseEntity.ok(fuelService.deleteFuel(id));
    }

    @GetMapping("/low-stock")
    public List<Fuel> getLowStockFuels() {
        return fuelService.getLowStockFuels();
    }
}
