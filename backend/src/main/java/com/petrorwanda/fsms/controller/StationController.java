package com.petrorwanda.fsms.controller;

import com.petrorwanda.fsms.model.Employee;
import com.petrorwanda.fsms.model.Supplier;
import com.petrorwanda.fsms.service.EmployeeService;
import com.petrorwanda.fsms.service.SupplierService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * StationController — REST API for station-related data.
 *
 * <p>Exposes employees (station staff) and suppliers so the React
 * stations page can display live data instead of hardcoded values.
 */
@RestController
@RequestMapping("/api/stations")
public class StationController {

    private final EmployeeService employeeService;
    private final SupplierService supplierService;

    public StationController(EmployeeService employeeService,
                             SupplierService supplierService) {
        this.employeeService = employeeService;
        this.supplierService = supplierService;
    }

    /** Returns all active station employees. */
    @GetMapping("/employees")
    public List<Employee> getEmployees() {
        return employeeService.getAllEmployees();
    }

    /** Returns all registered suppliers. */
    @GetMapping("/suppliers")
    public List<Supplier> getSuppliers() {
        return supplierService.getAllSuppliers();
    }

    /** Adds a new supplier. */
    @PostMapping("/suppliers")
    public ResponseEntity<Boolean> addSupplier(@RequestBody Supplier supplier) {
        return ResponseEntity.ok(supplierService.addSupplier(supplier));
    }

    /** Returns a summary of station operational data. */
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getSummary() {
        int employeeCount = employeeService.getAllEmployees().size();
        int supplierCount = supplierService.getAllSuppliers().size();
        return ResponseEntity.ok(Map.of(
            "activeEmployees", employeeCount,
            "registeredSuppliers", supplierCount,
            "stationName", "PetroRwanda HQ",
            "location", "Nyarugenge, Kigali",
            "status", "active"
        ));
    }
}
