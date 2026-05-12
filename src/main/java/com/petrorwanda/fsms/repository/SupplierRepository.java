package com.petrorwanda.fsms.repository;

import org.springframework.stereotype.Repository;

import com.petrorwanda.fsms.model.Supplier;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

/**
 * SupplierRepository — handles all database operations for Supplier entities.
 */
@Repository
public class SupplierRepository extends BaseRepository<Supplier> {

    public SupplierRepository() { super(); }

    @Override
    public List<Supplier> findAll() {
        List<Supplier> suppliers = new ArrayList<>();
        String sql = "SELECT * FROM suppliers ORDER BY companyName";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) suppliers.add(mapRow(rs));
            logger.log(Level.INFO, "Retrieved {0} suppliers.", suppliers.size());

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to retrieve suppliers: {0}", e.getMessage());
        }
        return suppliers;
    }

    @Override
    public Supplier findById(int id) {
        String sql = "SELECT * FROM suppliers WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to find supplier id={0}: {1}",
                    new Object[]{id, e.getMessage()});
        }
        return null;
    }

    @Override
    public boolean save(Supplier supplier) {
        String sql = "INSERT INTO suppliers (companyName, contactPerson, phone, fuelTypes) "
                   + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, supplier.getCompanyName());
            stmt.setString(2, supplier.getContactPerson());
            stmt.setString(3, supplier.getPhone());
            stmt.setString(4, supplier.getFuelTypes());
            int rows = stmt.executeUpdate();
            logger.log(Level.INFO, "Supplier saved: {0}", supplier.getCompanyName());
            return rows > 0;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to save supplier: {0}", e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Supplier supplier) {
        String sql = "UPDATE suppliers SET companyName=?, contactPerson=?, phone=?, fuelTypes=? "
                   + "WHERE id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, supplier.getCompanyName());
            stmt.setString(2, supplier.getContactPerson());
            stmt.setString(3, supplier.getPhone());
            stmt.setString(4, supplier.getFuelTypes());
            stmt.setInt(5, supplier.getId());
            int rows = stmt.executeUpdate();
            logger.log(Level.INFO, "Supplier updated: id={0}", supplier.getId());
            return rows > 0;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to update supplier id={0}: {1}",
                    new Object[]{supplier.getId(), e.getMessage()});
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM suppliers WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int rows = stmt.executeUpdate();
            logger.log(Level.INFO, "Supplier deleted: id={0}", id);
            return rows > 0;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to delete supplier id={0}: {1}",
                    new Object[]{id, e.getMessage()});
            return false;
        }
    }

    private Supplier mapRow(ResultSet rs) throws SQLException {
        Supplier s = new Supplier();
        s.setId(rs.getInt("id"));
        s.setCompanyName(rs.getString("companyName"));
        s.setContactPerson(rs.getString("contactPerson"));
        s.setPhone(rs.getString("phone"));
        s.setFuelTypes(rs.getString("fuelTypes"));
        return s;
    }
}
