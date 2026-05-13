package com.petrorwanda.fsms;

import com.petrorwanda.fsms.database.DatabaseManager;
import com.petrorwanda.fsms.model.Employee;
import com.petrorwanda.fsms.model.Fuel;
import com.petrorwanda.fsms.model.Sale;
import com.petrorwanda.fsms.model.Supplier;
import com.petrorwanda.fsms.model.User;
import com.petrorwanda.fsms.observer.StockObserver;
import com.petrorwanda.fsms.observer.ManagerAlertObserver;
import com.petrorwanda.fsms.repository.*;
import com.petrorwanda.fsms.service.*;
import com.petrorwanda.fsms.controller.AuthController;
import com.petrorwanda.fsms.controller.ReportsController;

import org.junit.jupiter.api.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.mockito.Mockito;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * FsmsTest — Comprehensive test suite for the PetroRwanda FSMS.
 *
 * <p>
 * Test categories:
 * - TC-001 to TC-005: Singleton pattern verification
 * - TC-006 to TC-012: Observer pattern verification
 * - TC-013 to TC-018: Fuel CRUD and business rules
 * - TC-019 to TC-023: Sale recording and stock deduction
 * - TC-024 to TC-026: Employee management
 * - TC-027 to TC-028: Supplier management
 *
 * <p>
 * Uses an in-memory SQLite DB (db.path=:memory:) so tests are
 * fully isolated and do not affect the production database.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class FsmsTest {

    private static FuelRepository fuelRepository;
    private static SaleRepository saleRepository;
    private static EmployeeRepository employeeRepository;
    private static SupplierRepository supplierRepository;
    private static UserRepository userRepository;
    private static FuelService fuelService;
    private static SaleService saleService;
    private static EmployeeService employeeService;
    private static SupplierService supplierService;
    private static AuthService authService;
    private static AuthController authController;
    private static ReportsController reportsController;

    @BeforeAll
    static void setupDatabase() {
        // Use in-memory SQLite database — isolates tests from production data
        System.setProperty("db.path", ":memory:");

        fuelRepository = new FuelRepository();
        saleRepository = new SaleRepository();
        employeeRepository = new EmployeeRepository();
        supplierRepository = new SupplierRepository();
        userRepository = new UserRepository();
        fuelService = new FuelService(fuelRepository);
        saleService = new SaleService(saleRepository, fuelRepository, fuelService);
        employeeService = new EmployeeService(employeeRepository);
        supplierService = new SupplierService(supplierRepository);
        authService = new AuthService(userRepository);
        authController = new AuthController(authService);
        reportsController = new ReportsController(saleService);
    }

    // ════════════════════════════════════════════════════════════════════════
    // TC-001 to TC-005 — Singleton Pattern Tests
    // ════════════════════════════════════════════════════════════════════════

    @Test
    @Order(1)
    @DisplayName("TC-001: DatabaseManager returns same instance on repeated calls")
    void tc001_singletonReturnsSameInstance() {
        DatabaseManager instance1 = DatabaseManager.getInstance();
        DatabaseManager instance2 = DatabaseManager.getInstance();
        assertSame(instance1, instance2,
                "Singleton must return the identical instance on every call.");
    }

    @Test
    @Order(2)
    @DisplayName("TC-002: DatabaseManager connection is not null")
    void tc002_connectionIsNotNull() {
        assertNotNull(DatabaseManager.getInstance().getConnection(),
                "Database connection must be established on singleton creation.");
    }

    @Test
    @Order(3)
    @DisplayName("TC-003: Singleton is thread-safe under concurrent access")
    void tc003_singletonIsThreadSafe() throws InterruptedException {
        // Launch 10 concurrent threads — all must get the same instance
        List<DatabaseManager> instances = new ArrayList<>();
        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < 10; i++) {
            Thread t = new Thread(() -> {
                synchronized (instances) {
                    instances.add(DatabaseManager.getInstance());
                }
            });
            threads.add(t);
        }
        for (Thread t : threads)
            t.start();
        for (Thread t : threads)
            t.join();

        // All 10 entries must be the exact same object
        DatabaseManager first = instances.get(0);
        for (DatabaseManager instance : instances) {
            assertSame(first, instance,
                    "All threads must receive the same Singleton instance.");
        }
    }

    @Test
    @Order(4)
    @DisplayName("TC-004: Seed data was inserted correctly — admin user exists")
    void tc004_seedDataInserted() throws Exception {
        var stmt = DatabaseManager.getInstance().getConnection()
                .prepareStatement("SELECT COUNT(*) FROM users WHERE username='admin'");
        var rs = stmt.executeQuery();
        rs.next();
        assertEquals(1, rs.getInt(1), "Default admin user must be seeded.");
    }

    @Test
    @Order(5)
    @DisplayName("TC-005: Seed fuels are present in the database")
    void tc005_seedFuelsPresent() {
        List<Fuel> fuels = fuelRepository.findAll();
        assertFalse(fuels.isEmpty(), "Seeded fuels must be present on startup.");
    }

    // ════════════════════════════════════════════════════════════════════════
    // TC-006 to TC-012 — Observer Pattern Tests
    // ════════════════════════════════════════════════════════════════════════

    @Test
    @Order(6)
    @DisplayName("TC-006: Observer can be registered on FuelService")
    void tc006_observerRegistration() {
        // A counter observer to verify it receives the notification
        int[] callCount = { 0 };
        StockObserver testObserver = (name, stock, reorder) -> callCount[0]++;

        fuelService.registerObserver(testObserver);
        fuelService.notifyObservers("Test Fuel", 100.0, 200.0);

        assertEquals(1, callCount[0], "Registered observer must receive the notification.");
        fuelService.removeObserver(testObserver);
    }

    @Test
    @Order(7)
    @DisplayName("TC-007: Removed observer does NOT receive notifications")
    void tc007_removedObserverNotNotified() {
        int[] callCount = { 0 };
        StockObserver testObserver = (name, stock, reorder) -> callCount[0]++;

        fuelService.registerObserver(testObserver);
        fuelService.removeObserver(testObserver);
        fuelService.notifyObservers("Test Fuel", 50.0, 200.0);

        assertEquals(0, callCount[0], "Removed observer must NOT receive notifications.");
    }

    @Test
    @Order(8)
    @DisplayName("TC-008: Multiple observers all receive the same notification")
    void tc008_multipleObserversNotified() {
        int[] count1 = { 0 };
        int[] count2 = { 0 };
        int[] count3 = { 0 };

        StockObserver obs1 = (n, s, r) -> count1[0]++;
        StockObserver obs2 = (n, s, r) -> count2[0]++;
        StockObserver obs3 = (n, s, r) -> count3[0]++;

        fuelService.registerObserver(obs1);
        fuelService.registerObserver(obs2);
        fuelService.registerObserver(obs3);
        fuelService.notifyObservers("Diesel", 150.0, 200.0);

        assertEquals(1, count1[0], "Observer 1 must be notified.");
        assertEquals(1, count2[0], "Observer 2 must be notified.");
        assertEquals(1, count3[0], "Observer 3 must be notified.");

        fuelService.removeObserver(obs1);
        fuelService.removeObserver(obs2);
        fuelService.removeObserver(obs3);
    }

    @Test
    @Order(9)
    @DisplayName("TC-009: Observer receives correct fuelName in notification")
    void tc009_observerReceivesCorrectFuelName() {
        String[] receivedName = { "" };
        StockObserver obs = (name, stock, reorder) -> receivedName[0] = name;

        fuelService.registerObserver(obs);
        fuelService.notifyObservers("Petrol RON 91", 100.0, 200.0);

        assertEquals("Petrol RON 91", receivedName[0],
                "Observer must receive the exact fuel name from the notification.");
        fuelService.removeObserver(obs);
    }

    @Test
    @Order(10)
    @DisplayName("TC-010: Stock deduction below reorder level triggers observer")
    void tc010_deductStockTriggersObserver() {
        // Add a test fuel with high stock
        Fuel testFuel = new Fuel("Test Petrol", "Petrol", 1200.0, 500.0, 200.0);
        fuelRepository.save(testFuel);

        Fuel saved = fuelRepository.findAll().stream()
                .filter(f -> f.getName().equals("Test Petrol"))
                .findFirst().orElse(null);
        assertNotNull(saved);

        boolean[] alertFired = { false };
        StockObserver observer = (name, stock, reorder) -> alertFired[0] = true;
        fuelService.registerObserver(observer);

        // Sell enough to drop below the 200L reorder level
        fuelService.deductStock(saved.getId(), 350.0);

        assertTrue(alertFired[0],
                "Observer must fire when stock drops below reorder level.");
        fuelService.removeObserver(observer);
    }

    @Test
    @Order(11)
    @DisplayName("TC-011: Stock above reorder level does NOT trigger observer")
    void tc011_noNotificationWhenStockIsAdequate() {
        Fuel testFuel = new Fuel("LPG Test", "LPG", 900.0, 1000.0, 200.0);
        fuelRepository.save(testFuel);

        Fuel saved = fuelRepository.findAll().stream()
                .filter(f -> f.getName().equals("LPG Test"))
                .findFirst().orElse(null);
        assertNotNull(saved);

        boolean[] alertFired = { false };
        fuelService.registerObserver((n, s, r) -> alertFired[0] = true);

        // Sell only 100L — leaves 900L, still well above 200L reorder
        fuelService.deductStock(saved.getId(), 100.0);

        assertFalse(alertFired[0],
                "Observer must NOT fire when stock remains above reorder level.");
    }

    @Test
    @Order(12)
    @DisplayName("TC-012: ManagerAlertObserver implements StockObserver interface")
    void tc012_managerAlertImplementsInterface() {
        StockObserver observer = new ManagerAlertObserver();
        // If this compiles and runs without ClassCastException, the interface is
        // correctly implemented
        assertDoesNotThrow(() -> observer.update("Diesel", 50.0, 200.0),
                "ManagerAlertObserver.update() must execute without exception.");
    }

    // ════════════════════════════════════════════════════════════════════════
    // TC-013 to TC-018 — Fuel CRUD Tests
    // ════════════════════════════════════════════════════════════════════════

    @Test
    @Order(13)
    @DisplayName("TC-013: A new fuel can be saved and retrieved")
    void tc013_saveFuel() {
        int initialCount = fuelRepository.findAll().size();
        Fuel newFuel = new Fuel("Super Diesel", "Diesel", 1350.0, 600.0, 150.0);
        boolean saved = fuelService.addFuel(newFuel);

        assertTrue(saved, "addFuel() must return true on success.");
        assertEquals(initialCount + 1, fuelRepository.findAll().size(),
                "Fuel count must increase by 1 after save.");
    }

    @Test
    @Order(14)
    @DisplayName("TC-014: Fuel with empty name is rejected")
    void tc014_emptyFuelNameRejected() {
        Fuel invalidFuel = new Fuel("", "Petrol", 1200.0, 500.0, 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> fuelService.addFuel(invalidFuel),
                "Empty fuel name must throw IllegalArgumentException.");
    }

    @Test
    @Order(15)
    @DisplayName("TC-015: Fuel with zero price is rejected")
    void tc015_zeroPriceRejected() {
        Fuel invalidFuel = new Fuel("Free Fuel", "Petrol", 0.0, 500.0, 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> fuelService.addFuel(invalidFuel),
                "Zero price must throw IllegalArgumentException.");
    }

    @Test
    @Order(16)
    @DisplayName("TC-016: Fuel stock updates correctly after deduction")
    void tc016_stockDeductionIsCorrect() {
        Fuel fuel = fuelRepository.findAll().stream()
                .filter(f -> f.getName().equals("Super Diesel"))
                .findFirst().orElse(null);
        assertNotNull(fuel);

        double stockBefore = fuel.getStockLiters();
        double quantitySold = 50.0;
        fuelService.deductStock(fuel.getId(), quantitySold);

        Fuel updated = fuelRepository.findById(fuel.getId());
        assertEquals(stockBefore - quantitySold, updated.getStockLiters(), 0.01,
                "Stock must decrease by exactly the quantity sold.");
    }

    @Test
    @Order(17)
    @DisplayName("TC-017: Selling more than available stock is rejected")
    void tc017_oversellRejected() {
        Fuel fuel = new Fuel("Small Tank Fuel", "Petrol", 1200.0, 100.0, 20.0);
        fuelRepository.save(fuel);
        Fuel saved = fuelRepository.findAll().stream()
                .filter(f -> f.getName().equals("Small Tank Fuel")).findFirst().orElse(null);
        assertNotNull(saved);

        assertThrows(IllegalArgumentException.class,
                () -> fuelService.deductStock(saved.getId(), 500.0),
                "Oversell must throw IllegalArgumentException.");
    }

    @Test
    @Order(18)
    @DisplayName("TC-018: Fuel isLowStock() returns true when at reorder level")
    void tc018_lowStockFlagIsCorrect() {
        Fuel fuel = new Fuel("Low Fuel", "Diesel", 1200.0, 200.0, 200.0);
        assertTrue(fuel.isLowStock(),
                "isLowStock() must be true when stockLiters equals reorderLevel.");
    }

    // ════════════════════════════════════════════════════════════════════════
    // TC-019 to TC-023 — Sale Tests
    // ════════════════════════════════════════════════════════════════════════

    @Test
    @Order(19)
    @DisplayName("TC-019: A valid sale is recorded and persisted")
    void tc019_recordValidSale() {
        // Use seeded employee (id=1) and a fuel with adequate stock
        Fuel fuel = fuelRepository.findAll().stream()
                .filter(f -> f.getStockLiters() > 50).findFirst().orElse(null);
        assertNotNull(fuel, "A fuel with sufficient stock must exist for sale test.");

        int salesBefore = saleRepository.findAll().size();
        boolean success = saleService.recordSale(
                fuel.getId(), 1, 20.0, "Cash");

        assertTrue(success, "recordSale() must return true on success.");
        assertEquals(salesBefore + 1, saleRepository.findAll().size(),
                "Sale count must increase by 1 after recording.");
    }

    @Test
    @Order(20)
    @DisplayName("TC-020: Total amount is computed correctly (quantity × price)")
    void tc020_totalAmountComputedCorrectly() {
        Fuel fuel = fuelRepository.findById(1); // Petrol RON 91 — price 1350
        assertNotNull(fuel);

        double quantity = 10.0;
        double expectedTotal = quantity * fuel.getPricePerLiter();

        saleService.recordSale(fuel.getId(), 1, quantity, "MoMo");

        List<Sale> sales = saleRepository.findAll();
        Sale lastSale = sales.get(0); // Most recent is first

        assertEquals(expectedTotal, lastSale.getTotalAmount(), 0.01,
                "Total amount must equal quantity × pricePerLiter.");
    }

    @Test
    @Order(21)
    @DisplayName("TC-021: Stock is reduced after a sale is recorded")
    void tc021_stockReducedAfterSale() {
        Fuel fuelBefore = fuelRepository.findById(1);
        assertNotNull(fuelBefore);

        double stockBefore = fuelBefore.getStockLiters();
        double quantitySold = 5.0;
        saleService.recordSale(1, 1, quantitySold, "Card");

        Fuel fuelAfter = fuelRepository.findById(1);
        assertEquals(stockBefore - quantitySold, fuelAfter.getStockLiters(), 0.01,
                "Stock must be reduced after a sale is recorded.");
    }

    @Test
    @Order(22)
    @DisplayName("TC-022: Sale with invalid fuel ID fails gracefully")
    void tc022_invalidFuelIdFails() {
        int nonExistentFuelId = 99999;
        boolean result = saleService.recordSale(nonExistentFuelId, 1, 10.0, "Cash");
        assertFalse(result, "Sale with non-existent fuel ID must return false.");
    }

    @Test
    @Order(23)
    @DisplayName("TC-023: Sale records are immutable — update returns false")
    void tc023_saleRecordsAreImmutable() {
        Sale fakeSale = new Sale(1, 1, 10.0, 13500.0, "Cash");
        fakeSale.setId(1);
        boolean updated = saleRepository.update(fakeSale);
        assertFalse(updated, "Sale records must be immutable — update must return false.");
    }

    // ════════════════════════════════════════════════════════════════════════
    // TC-024 to TC-026 — Employee Tests
    // ════════════════════════════════════════════════════════════════════════

    @Test
    @Order(24)
    @DisplayName("TC-024: A new employee is saved and appears in findAll()")
    void tc024_saveEmployee() {
        int before = employeeRepository.findAll().size();
        Employee emp = new Employee("Alice", "Uwimana", "Cashier", 80000.0);
        boolean saved = employeeService.addEmployee(emp);

        assertTrue(saved);
        assertEquals(before + 1, employeeRepository.findAll().size());
    }

    @Test
    @Order(25)
    @DisplayName("TC-025: Employee below minimum salary is rejected")
    void tc025_belowMinSalaryRejected() {
        Employee emp = new Employee("Bob", "Nkusi", "Attendant", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> employeeService.addEmployee(emp),
                "Salary below 30,000 RWF must throw IllegalArgumentException.");
    }

    @Test
    @Order(26)
    @DisplayName("TC-026: Deactivated employee no longer appears in findAll()")
    void tc026_deactivatedEmployeeHidden() {
        Employee emp = new Employee("Temp", "Worker", "Pump Attendant", 50000.0);
        employeeService.addEmployee(emp);

        Employee saved = employeeRepository.findAll().stream()
                .filter(e -> e.getFirstName().equals("Temp"))
                .findFirst().orElse(null);
        assertNotNull(saved);

        employeeService.deactivateEmployee(saved.getId());

        boolean stillActive = employeeRepository.findAll().stream()
                .anyMatch(e -> e.getId() == saved.getId());
        assertFalse(stillActive,
                "Deactivated employee must not appear in active employee list.");
    }

    // ════════════════════════════════════════════════════════════════════════
    // TC-027 to TC-028 — Supplier Tests
    // ════════════════════════════════════════════════════════════════════════

    @Test
    @Order(27)
    @DisplayName("TC-027: A new supplier is saved and retrieved")
    void tc027_saveSupplier() {
        int before = supplierRepository.findAll().size();
        Supplier s = new Supplier("RwandaFuel Ltd", "Mukiza Paul",
                "+250788999000", "Petrol, Diesel");
        boolean saved = supplierService.addSupplier(s);

        assertTrue(saved);
        assertEquals(before + 1, supplierRepository.findAll().size());
    }

    @Test
    @Order(28)
    @DisplayName("TC-028: Supplier with empty company name is rejected")
    void tc028_emptySupplierNameRejected() {
        Supplier s = new Supplier("", "No Name", "+250000000000", "Petrol");
        assertThrows(IllegalArgumentException.class,
                () -> supplierService.addSupplier(s),
                "Empty company name must throw IllegalArgumentException.");
    }

    // ════════════════════════════════════════════════════════════════════════
    // TC-029 to TC-035 — Authentication Tests
    // ════════════════════════════════════════════════════════════════════════

    @Test
    @Order(29)
    @DisplayName("TC-029: Successful login with correct credentials")
    void tc029_successfulLogin() {
        // Test login with seeded admin user        // First, let's check what the actual stored hash is
        User dbUser = userRepository.findByUsername("admin");
        assertNotNull(dbUser, "Admin user should exist in database");
        assertNotNull(dbUser.getPassword(), "Password should be stored");
        
        // Test the login
        User result = authService.login("admin", "admin123");
        assertNotNull(result, "Login should succeed with correct credentials");
        assertEquals("admin", result.getUsername());
        assertEquals("MANAGER", result.getRole());
        assertNull(result.getPassword(), "Password should not be returned in User object");
    }

    @Test
    @Order(30)
    @DisplayName("TC-030: Failed login with incorrect password")
    void tc030_failedLoginWrongPassword() {
        User result = authService.login("admin", "wrongpassword");
        assertNull(result, "Login should fail with incorrect password");
    }

    @Test
    @Order(31)
    @DisplayName("TC-031: Failed login with non-existent username")
    void tc031_failedLoginNonExistentUser() {
        User result = authService.login("nonexistent", "admin123");
        assertNull(result, "Login should fail with non-existent username");
    }

    @Test
    @Order(32)
    @DisplayName("TC-032: Password hashing works correctly")
    void tc032_passwordHashing() {
        String plainPassword = "testpassword";
        String hashed = authService.hashPassword(plainPassword);

        assertNotNull(hashed, "Hashed password should not be null");
        assertNotEquals(plainPassword, hashed, "Hashed password should differ from plain text");
        assertTrue(hashed.startsWith("$2a$"), "Should use BCrypt hashing format");
    }

    @Test
    @Order(33)
    @DisplayName("TC-033: AuthController login endpoint works")
    void tc033_authControllerLogin() {
        Map<String, String> credentials = new HashMap<>();
        credentials.put("username", "admin");
        credentials.put("password", "admin123");

        // Provide a mock HttpServletRequest so the controller can create a session
        jakarta.servlet.http.HttpServletRequest mockRequest =
            Mockito.mock(jakarta.servlet.http.HttpServletRequest.class);
        jakarta.servlet.http.HttpSession mockSession =
            Mockito.mock(jakarta.servlet.http.HttpSession.class);
        Mockito.when(mockRequest.getSession(true)).thenReturn(mockSession);

        @SuppressWarnings("unchecked")
        ResponseEntity<User> response =
            (ResponseEntity<User>) authController.login(credentials, mockRequest);
        assertNotNull(response, "Controller response should not be null");
        assertEquals(HttpStatus.OK, response.getStatusCode());
        User user = response.getBody();
        assertNotNull(user, "User should not be null");
        assertEquals("admin", user.getUsername());
    }

    // ════════════════════════════════════════════════════════════════════════
    // TC-034 to TC-040 — Reports Tests
    // ════════════════════════════════════════════════════════════════════════

    @Test
    @Order(34)
    @DisplayName("TC-034: CSV report generation includes headers")
    void tc034_csvReportHeaders() throws java.io.IOException {
        ResponseEntity<byte[]> response = reportsController.exportSalesReportCsv();
        assertNotNull(response, "CSV response should not be null");
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        byte[] csvBytes = response.getBody();
        assertNotNull(csvBytes, "CSV bytes should not be null");
        String csv = new String(csvBytes);
        assertTrue(csv.contains("ID,Fuel ID,Employee ID,Quantity Liters,Total Amount,Payment Method,Sale Date"),
                "CSV should contain proper headers");
    }

    @Test
    @Order(35)
    @DisplayName("TC-035: CSV report includes seeded data")
    void tc035_csvReportData() throws java.io.IOException {
        // First create a test sale
        Fuel fuel = fuelRepository.findAll().get(0);
        boolean success = saleService.recordSale(fuel.getId(), 1, 50.0, "Cash");
        assertTrue(success, "Sale should be recorded successfully");
        
        ResponseEntity<byte[]> response = reportsController.exportSalesReportCsv();
        byte[] csvBytes = response.getBody();
        String csv = new String(csvBytes);
        assertTrue(csv.contains("50.0"), "CSV should contain liters sold");
    }

    @Test
    @Order(36)
    @DisplayName("TC-036: CSV report has proper structure")
    void tc036_csvReportStructure() throws java.io.IOException {
        ResponseEntity<byte[]> response = reportsController.exportSalesReportCsv();
        byte[] csvBytes = response.getBody();
        String csv = new String(csvBytes);
        String[] lines = csv.split("\n");
        assertTrue(lines.length >= 2, "CSV should have header and at least one data line");
        
        // 7 fields (ID,FuelID,EmployeeID,Qty,Total,Payment,Date) = 6 commas per data line
        for (int i = 1; i < lines.length; i++) {
            int commaCount = lines[i].length() - lines[i].replace(",", "").length();
            assertEquals(6, commaCount, "Each data line should have 6 commas (7 fields)");
        }
    }

    @Test
    @Order(37)
    @DisplayName("TC-037: Reports controller CSV always contains the header line")
    void tc037_csvAlwaysHasHeader() throws java.io.IOException {
        // Sales are immutable (audit trail) — verify header is always present regardless of data
        ResponseEntity<byte[]> response = reportsController.exportSalesReportCsv();
        byte[] csvBytes = response.getBody();
        assertNotNull(csvBytes);
        String csv = new String(csvBytes);
        String[] lines = csv.split("\n");
        assertTrue(lines.length >= 1, "CSV must always have at least the header line");
        assertTrue(lines[0].contains("ID,Fuel ID,Employee ID"),
            "Header must always be present");
    }

    @Test
    @Order(38)
    @DisplayName("TC-038: Code coverage - AuthService methods tested")
    void tc038_authServiceCoverage() {
        // Test hashPassword method
        String hash1 = authService.hashPassword("password");
        String hash2 = authService.hashPassword("password");

        assertNotNull(hash1);
        assertNotNull(hash2);
        assertNotEquals(hash1, hash2, "BCrypt should generate different hashes for same password");

        // Verify both hashes work for the same password
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        assertTrue(encoder.matches("password", hash1));
        assertTrue(encoder.matches("password", hash2));
    }

    @Test
    @Order(39)
    @DisplayName("TC-039: Integration test - full login flow")
    void tc039_fullLoginFlow() {
        // Test complete authentication flow
        User loginResult = authService.login("admin", "admin123");
        assertNotNull(loginResult);

        // Verify user details are correct
        assertEquals("admin", loginResult.getUsername());
        assertEquals("MANAGER", loginResult.getRole());
        assertNull(loginResult.getPassword());
    }

    @Test
    @Order(40)
    @DisplayName("TC-040: Security test - no password leakage")
    void tc040_noPasswordLeakage() {
        User user = authService.login("admin", "admin123");
        assertNotNull(user);

        // Ensure password is never exposed
        assertNull(user.getPassword(), "Password field should always be null in returned User objects");

        // Verify password is still in database (for internal use)
        User dbUser = userRepository.findByUsername("admin");
        assertNotNull(dbUser.getPassword(), "Password should exist in database");
        assertTrue(dbUser.getPassword().startsWith("$2a$"), "Database password should be hashed");
    }
}
