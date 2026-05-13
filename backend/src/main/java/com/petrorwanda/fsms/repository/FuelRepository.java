package com.petrorwanda.fsms.repository;

import com.petrorwanda.fsms.model.Fuel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

import org.springframework.stereotype.Repository;

/**
 * FuelRepository — handles all database operations for Fuel entities.
 *
 * <p>Controllers and services NEVER write SQL directly — they call
 * methods on this repository. Replacing SQLite with PostgreSQL only
 * requires changing this file; nothing else in the codebase changes.
 *
 * <p>All SQL uses parameterised queries (PreparedStatement with ? placeholders)
 * to prevent SQL injection attacks — a core secure coding practice.
 */
@Repository
public class FuelRepository extends BaseRepository<Fuel> {

    public FuelRepository() {
        super();
    }

    @Override
    public List<Fuel> findAll() {
        List<Fuel> fuels = new ArrayList<>();
        String sql = "SELECT id, name, fuelType, pricePerLiter, stockLiters, reorderLevel FROM fuels";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                fuels.add(mapRow(rs));
            }
            logger.log(Level.INFO, "Retrieved {0} fuel records.", fuels.size());

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to retrieve fuels: {0}", e.getMessage());
        }
        return fuels;
    }

    @Override
    public Fuel findById(int id) {
        String sql = "SELECT id, name, fuelType, pricePerLiter, stockLiters, reorderLevel "
                   + "FROM fuels WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to find fuel by id={0}: {1}",
                    new Object[]{id, e.getMessage()});
        }
        return null;
    }

    @Override
    public boolean save(Fuel fuel) {
        String sql = "INSERT INTO fuels (name, fuelType, pricePerLiter, stockLiters, reorderLevel) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, fuel.getName());
            stmt.setString(2, fuel.getFuelType());
            stmt.setDouble(3, fuel.getPricePerLiter());
            stmt.setDouble(4, fuel.getStockLiters());
            stmt.setDouble(5, fuel.getReorderLevel());

            int rowsAffected = stmt.executeUpdate();
            logger.log(Level.INFO, "Fuel saved: {0}", fuel.getName());
            return rowsAffected > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to save fuel '{0}': {1}",
                    new Object[]{fuel.getName(), e.getMessage()});
            return false;
        }
    }

    @Override
    public boolean update(Fuel fuel) {
        String sql = "UPDATE fuels SET name=?, fuelType=?, pricePerLiter=?, "
                   + "stockLiters=?, reorderLevel=? WHERE id=?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, fuel.getName());
            stmt.setString(2, fuel.getFuelType());
            stmt.setDouble(3, fuel.getPricePerLiter());
            stmt.setDouble(4, fuel.getStockLiters());
            stmt.setDouble(5, fuel.getReorderLevel());
            stmt.setInt(6, fuel.getId());

            int rowsAffected = stmt.executeUpdate();
            logger.log(Level.INFO, "Fuel updated: id={0}", fuel.getId());
            return rowsAffected > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to update fuel id={0}: {1}",
                    new Object[]{fuel.getId(), e.getMessage()});
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM fuels WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();
            logger.log(Level.INFO, "Fuel deleted: id={0}", id);
            return rowsAffected > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to delete fuel id={0}: {1}",
                    new Object[]{id, e.getMessage()});
            return false;
        }
    }

    /**
     * Returns all fuels whose current stock is at or below the reorder level.
     * Used by FuelService to determine whether to trigger Observer notifications.
     */
    public List<Fuel> findLowStockFuels() {
        List<Fuel> lowStock = new ArrayList<>();
        String sql = "SELECT * FROM fuels WHERE stockLiters <= reorderLevel";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lowStock.add(mapRow(rs));
            }
            logger.log(Level.INFO, "{0} fuels are below reorder level.", lowStock.size());

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to retrieve low-stock fuels: {0}", e.getMessage());
        }
        return lowStock;
    }

    /**
     * Updates only the stock level for a given fuel.
     * Called after each sale to deduct the dispensed quantity.
     */
    public boolean updateStock(int fuelId, double newStockLiters) {
        String sql = "UPDATE fuels SET stockLiters = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDouble(1, newStockLiters);
            stmt.setInt(2, fuelId);
            int rowsAffected = stmt.executeUpdate();
            logger.log(Level.INFO,
                "Stock updated: fuelId={0}, newStock={1}L", new Object[]{fuelId, newStockLiters});
            return rowsAffected > 0;

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to update stock for fuelId={0}: {1}",
                    new Object[]{fuelId, e.getMessage()});
            return false;
        }
    }

    /**
     * Maps a ResultSet row to a Fuel object.
     * Centralising this mapping prevents duplication across findAll and findById.
     */
    private Fuel mapRow(ResultSet rs) throws SQLException {
        Fuel fuel = new Fuel();
        fuel.setId(rs.getInt("id"));
        fuel.setName(rs.getString("name"));
        fuel.setFuelType(rs.getString("fuelType"));
        fuel.setPricePerLiter(rs.getDouble("pricePerLiter"));
        fuel.setStockLiters(rs.getDouble("stockLiters"));
        fuel.setReorderLevel(rs.getDouble("reorderLevel"));
        return fuel;
    }
}
