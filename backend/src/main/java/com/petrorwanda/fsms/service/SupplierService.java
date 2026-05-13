package com.petrorwanda.fsms.service;

import org.springframework.stereotype.Service;

import com.petrorwanda.fsms.model.Supplier;
import com.petrorwanda.fsms.repository.SupplierRepository;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * SupplierService — Business logic for supplier management.
 * SOLID — Single Responsibility: only handles supplier-related rules.
 */
@Service
public class SupplierService {

    private static final Logger LOGGER = Logger.getLogger(SupplierService.class.getName());

    private final SupplierRepository supplierRepository;

    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    public List<Supplier> getAllSuppliers() {
        return supplierRepository.findAll();
    }

    public Supplier getSupplierById(int id) {
        return supplierRepository.findById(id);
    }

    public boolean addSupplier(Supplier supplier) {
        validateSupplier(supplier);
        boolean saved = supplierRepository.save(supplier);
        if (saved) {
            LOGGER.log(Level.INFO, "Supplier added: {0}", supplier.getCompanyName());
        }
        return saved;
    }

    public boolean updateSupplier(Supplier supplier) {
        validateSupplier(supplier);
        return supplierRepository.update(supplier);
    }

    public boolean deleteSupplier(int id) {
        return supplierRepository.delete(id);
    }

    private void validateSupplier(Supplier supplier) {
        if (supplier.getCompanyName() == null || supplier.getCompanyName().isBlank()) {
            throw new IllegalArgumentException("Company name cannot be empty.");
        }
        if (supplier.getPhone() == null || supplier.getPhone().isBlank()) {
            throw new IllegalArgumentException("Phone number cannot be empty.");
        }
    }
}
