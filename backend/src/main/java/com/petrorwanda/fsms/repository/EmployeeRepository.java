package com.petrorwanda.fsms.repository;

import org.springframework.stereotype.Repository;

import com.petrorwanda.fsms.model.Employee;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

/**
 * EmployeeRepository — handles all database operations for Employee entities.
 * Uses soft-delete: employees are deactivated (isActive=0) rather than
 * deleted, preserving referential integrity with the sales table.
 */
@Repository
public class EmployeeRepository extends BaseRepository<Employee> {

    public EmployeeRepository() { super(); }

    @Override
    public List<Employee> findAll() {
        List<Employee> employees = new ArrayList<>();
        // Only retrieve active employees — soft-deleted ones are excluded
        String sql = "SELECT * FROM employees WHERE isActive = 1";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                employees.add(mapRow(rs));
            }
            logger.log(Level.INFO, "Retrieved {0} active employees.", employees.size());

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to retrieve employees: {0}", e.getMessage());
        }
        return employees;
    }

    @Override
    public Employee findById(int id) {
        String sql = "SELECT * FROM employees WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to find employee id={0}: {1}",
                    new Object[]{id, e.getMessage()});
        }
        return null;
    }

    @Override
    public boolean save(Employee employee) {
        String sql = "INSERT INTO employees (firstName, lastName, role, salary, isActive) "
                   + "VALUES (?, ?, ?, ?, 1)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, employee.getFirstName());
            stmt.setString(2, employee.getLastName());
            stmt.setString(3, employee.getRole());
            stmt.setDouble(4, employee.getSalary());
            int rows = stmt.executeUpdate();
            logger.log(Level.INFO, "Employee saved: {0}", employee.getFullName());
            return rows > 0;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to save employee: {0}", e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Employee employee) {
        String sql = "UPDATE employees SET firstName=?, lastName=?, role=?, salary=? WHERE id=?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, employee.getFirstName());
            stmt.setString(2, employee.getLastName());
            stmt.setString(3, employee.getRole());
            stmt.setDouble(4, employee.getSalary());
            stmt.setInt(5, employee.getId());
            int rows = stmt.executeUpdate();
            logger.log(Level.INFO, "Employee updated: id={0}", employee.getId());
            return rows > 0;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to update employee id={0}: {1}",
                    new Object[]{employee.getId(), e.getMessage()});
            return false;
        }
    }

    /** Soft-delete: sets isActive=0 instead of removing the row. */
    @Override
    public boolean delete(int id) {
        String sql = "UPDATE employees SET isActive = 0 WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int rows = stmt.executeUpdate();
            logger.log(Level.INFO, "Employee soft-deleted: id={0}", id);
            return rows > 0;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to soft-delete employee id={0}: {1}",
                    new Object[]{id, e.getMessage()});
            return false;
        }
    }

    private Employee mapRow(ResultSet rs) throws SQLException {
        Employee emp = new Employee();
        emp.setId(rs.getInt("id"));
        emp.setFirstName(rs.getString("firstName"));
        emp.setLastName(rs.getString("lastName"));
        emp.setRole(rs.getString("role"));
        emp.setSalary(rs.getDouble("salary"));
        emp.setActive(rs.getInt("isActive") == 1);
        return emp;
    }
}
