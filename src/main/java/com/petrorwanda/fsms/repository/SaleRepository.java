package com.petrorwanda.fsms.repository;

import com.petrorwanda.fsms.model.Sale;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

import org.springframework.stereotype.Repository;

/**
 * SaleRepository — handles all database operations for Sale entities.
 * Uses JOIN queries to include fuel and employee names in results,
 * so the UI can display meaningful data without extra lookups.
 */
@Repository
public class SaleRepository extends BaseRepository<Sale> {

    public SaleRepository() { super(); }

    @Override
    public List<Sale> findAll() {
        List<Sale> sales = new ArrayList<>();
        // JOIN with fuels and employees to get display names in one query
        String sql = "SELECT s.id, s.fuelId, s.employeeId, s.quantityLiters, "
                   + "s.totalAmount, s.paymentMethod, s.saleDate, "
                   + "f.name AS fuelName, "
                   + "(e.firstName || ' ' || e.lastName) AS employeeName "
                   + "FROM sales s "
                   + "JOIN fuels f ON s.fuelId = f.id "
                   + "JOIN employees e ON s.employeeId = e.id "
                   + "ORDER BY s.id DESC";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                sales.add(mapRow(rs));
            }
            logger.log(Level.INFO, "Retrieved {0} sale records.", sales.size());

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to retrieve sales: {0}", e.getMessage());
        }
        return sales;
    }

    @Override
    public Sale findById(int id) {
        String sql = "SELECT s.*, f.name AS fuelName, "
                   + "(e.firstName || ' ' || e.lastName) AS employeeName "
                   + "FROM sales s "
                   + "JOIN fuels f ON s.fuelId = f.id "
                   + "JOIN employees e ON s.employeeId = e.id "
                   + "WHERE s.id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to find sale id={0}: {1}",
                    new Object[]{id, e.getMessage()});
        }
        return null;
    }

    @Override
    public boolean save(Sale sale) {
        String sql = "INSERT INTO sales (fuelId, employeeId, quantityLiters, totalAmount, paymentMethod) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, sale.getFuelId());
            stmt.setInt(2, sale.getEmployeeId());
            stmt.setDouble(3, sale.getQuantityLiters());
            stmt.setDouble(4, sale.getTotalAmount());
            stmt.setString(5, sale.getPaymentMethod());
            int rows = stmt.executeUpdate();
            logger.log(Level.INFO, "Sale recorded: {0}L of fuel id={1}",
                    new Object[]{sale.getQuantityLiters(), sale.getFuelId()});
            return rows > 0;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to save sale: {0}", e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Sale sale) {
        // Sales are immutable after recording — this is intentional for audit integrity
        logger.log(Level.WARNING, "Sale records are immutable. Update not permitted.");
        return false;
    }

    @Override
    public boolean delete(int id) {
        // Sales are kept for audit purposes — hard delete is not allowed
        logger.log(Level.WARNING, "Sale records cannot be deleted. Audit trail must be preserved.");
        return false;
    }

    /** Returns the total revenue grouped by payment method. */
    public List<String[]> getRevenueByPaymentMethod() {
        List<String[]> results = new ArrayList<>();
        String sql = "SELECT paymentMethod, SUM(totalAmount) AS total "
                   + "FROM sales GROUP BY paymentMethod";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                results.add(new String[]{
                    rs.getString("paymentMethod"),
                    String.format("%.0f", rs.getDouble("total"))
                });
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to get revenue by payment: {0}", e.getMessage());
        }
        return results;
    }

    private Sale mapRow(ResultSet rs) throws SQLException {
        Sale sale = new Sale();
        sale.setId(rs.getInt("id"));
        sale.setFuelId(rs.getInt("fuelId"));
        sale.setEmployeeId(rs.getInt("employeeId"));
        sale.setQuantityLiters(rs.getDouble("quantityLiters"));
        sale.setTotalAmount(rs.getDouble("totalAmount"));
        sale.setPaymentMethod(rs.getString("paymentMethod"));
        sale.setSaleDate(rs.getString("saleDate"));
        sale.setFuelName(rs.getString("fuelName"));
        sale.setEmployeeName(rs.getString("employeeName"));
        return sale;
    }
}
