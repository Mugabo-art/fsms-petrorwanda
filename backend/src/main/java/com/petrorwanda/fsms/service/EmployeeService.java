package com.petrorwanda.fsms.service;

import org.springframework.stereotype.Service;

import com.petrorwanda.fsms.model.Employee;
import com.petrorwanda.fsms.repository.EmployeeRepository;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * EmployeeService — Business logic for employee management.
 * SOLID — Single Responsibility: only handles employee-related rules.
 */
@Service
public class EmployeeService {

    private static final Logger LOGGER = Logger.getLogger(EmployeeService.class.getName());

    // Minimum salary allowed by company policy (RWF)
    private static final double MIN_SALARY_RWF = 30000.0;

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Employee getEmployeeById(int id) {
        return employeeRepository.findById(id);
    }

    /**
     * Adds a new employee after validating business rules.
     *
     * @param employee the employee to add
     * @return true if saved successfully
     * @throws IllegalArgumentException if validation fails
     */
    public boolean addEmployee(Employee employee) {
        validateEmployee(employee);
        boolean saved = employeeRepository.save(employee);
        if (saved) {
            LOGGER.log(Level.INFO, "Employee added: {0}", employee.getFullName());
        }
        return saved;
    }

    public boolean updateEmployee(Employee employee) {
        validateEmployee(employee);
        return employeeRepository.update(employee);
    }

    /** Soft-deletes the employee (sets isActive = false). */
    public boolean deactivateEmployee(int id) {
        boolean result = employeeRepository.delete(id);
        if (result) {
            LOGGER.log(Level.INFO, "Employee deactivated: id={0}", id);
        }
        return result;
    }

    private void validateEmployee(Employee employee) {
        if (employee.getFirstName() == null || employee.getFirstName().isBlank()) {
            throw new IllegalArgumentException("First name cannot be empty.");
        }
        if (employee.getLastName() == null || employee.getLastName().isBlank()) {
            throw new IllegalArgumentException("Last name cannot be empty.");
        }
        if (employee.getSalary() < MIN_SALARY_RWF) {
            throw new IllegalArgumentException(
                "Salary must be at least " + MIN_SALARY_RWF + " RWF.");
        }
    }
}
