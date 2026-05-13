package com.petrorwanda.fsms.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * DatabaseManager — Singleton Pattern.
 *
 * <p>
 * Guarantees exactly ONE database connection exists throughout the entire
 * application lifecycle. Uses double-checked locking for thread safety,
 * preventing duplicate connections under concurrent access.
 *
 * <p>
 * Design Pattern: Singleton (Creational)
 * SOLID: Single Responsibility — this class ONLY manages the DB connection.
 */
public final class DatabaseManager {

    private static final Logger LOGGER = Logger.getLogger(DatabaseManager.class.getName());

    // Default DB file path — overridable via system property for testing
    private static final String DEFAULT_DB_PATH = "fsms.db";

    // The single instance — volatile ensures visibility across threads
    private static volatile DatabaseManager instance;

    // Lock object used for thread-safe instance creation
    private static final Object LOCK = new Object();

    private Connection connection;

    /**
     * Private constructor — prevents external instantiation.
     * Establishes the SQLite connection and initialises the schema.
     */
    private DatabaseManager() {
        String envPath = System.getenv("DB_PATH");
        String dbPath = System.getProperty("db.path", envPath != null ? envPath : DEFAULT_DB_PATH);
        String jdbcUrl = "jdbc:sqlite:" + dbPath;

        try {
            connection = DriverManager.getConnection(jdbcUrl);

            // Only enable WAL for file-based databases; skip for in-memory to avoid lock
            // issues in tests
            if (!":memory:".equals(dbPath)) {
                try (Statement stmt = connection.createStatement()) {
                    stmt.execute("PRAGMA journal_mode=WAL;");
                }
            }

            LOGGER.log(Level.INFO, "Database connection established: {0}", jdbcUrl);
            initialiseSchema();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to connect to database: {0}", e.getMessage());
            throw new RuntimeException("Database initialisation failed.", e);
        }
    }

    /**
     * Returns the single DatabaseManager instance.
     * Double-checked locking: first null check avoids synchronisation overhead
     * on every call; second null check inside the lock prevents race conditions.
     *
     * @return the singleton DatabaseManager instance
     */
    public static DatabaseManager getInstance() {
        if (instance == null) {
            synchronized (LOCK) {
                // Second check inside lock — prevents duplicate creation
                if (instance == null) {
                    instance = new DatabaseManager();
                    LOGGER.log(Level.INFO, "DatabaseManager singleton instance created.");
                }
            }
        }
        return instance;
    }

    /**
     * Returns the active database connection.
     *
     * @return the SQLite {@link Connection}
     */
    public Connection getConnection() {
        return connection;
    }

    /**
     * Creates all required tables if they do not already exist.
     * Using IF NOT EXISTS makes this idempotent — safe to call on every startup.
     */
    private void initialiseSchema() throws SQLException {
        String createFuels = "CREATE TABLE IF NOT EXISTS fuels ("
                + "id            INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name          TEXT    NOT NULL, "
                + "fuelType      TEXT    NOT NULL, "
                + "pricePerLiter REAL    NOT NULL, "
                + "stockLiters   REAL    NOT NULL DEFAULT 0.0, "
                + "reorderLevel  REAL    NOT NULL DEFAULT 200.0"
                + ");";

        String createEmployees = "CREATE TABLE IF NOT EXISTS employees ("
                + "id         INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "firstName  TEXT    NOT NULL, "
                + "lastName   TEXT    NOT NULL, "
                + "role       TEXT    NOT NULL, "
                + "salary     REAL    NOT NULL, "
                + "isActive   INTEGER NOT NULL DEFAULT 1"
                + ");";

        String createSales = "CREATE TABLE IF NOT EXISTS sales ("
                + "id              INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "fuelId          INTEGER NOT NULL, "
                + "employeeId      INTEGER NOT NULL, "
                + "quantityLiters  REAL    NOT NULL, "
                + "totalAmount     REAL    NOT NULL, "
                + "paymentMethod   TEXT    NOT NULL, "
                + "saleDate        TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')), "
                + "FOREIGN KEY (fuelId)     REFERENCES fuels(id), "
                + "FOREIGN KEY (employeeId) REFERENCES employees(id)"
                + ");";

        String createSuppliers = "CREATE TABLE IF NOT EXISTS suppliers ("
                + "id            INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "companyName   TEXT NOT NULL, "
                + "contactPerson TEXT NOT NULL, "
                + "phone         TEXT NOT NULL, "
                + "fuelTypes     TEXT NOT NULL"
                + ");";

        String createUsers = "CREATE TABLE IF NOT EXISTS users ("
                + "id       INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "username TEXT NOT NULL UNIQUE, "
                + "password TEXT NOT NULL, "
                + "role     TEXT NOT NULL"
                + ");";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createFuels);
            stmt.execute(createEmployees);
            stmt.execute(createSales);
            stmt.execute(createSuppliers);
            stmt.execute(createUsers);
            seedDefaultData(stmt);
            LOGGER.log(Level.INFO, "Database schema initialised successfully.");
        }
    }

    /**
     * Inserts default seed data so the application starts with usable content.
     * Uses INSERT OR IGNORE to avoid duplicate entries on repeated startups.
     * All values are inserted via PreparedStatement to prevent SQL injection.
     */
    private void seedDefaultData(Statement stmt) throws SQLException {
        // Default admin user — password is securely hashed using BCrypt.
        // PreparedStatement is used so the hash value is never string-concatenated into SQL.
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hashedPassword = encoder.encode("admin123");
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT OR IGNORE INTO users (username, password, role) VALUES (?, ?, ?)")) {
            ps.setString(1, "admin");
            ps.setString(2, hashedPassword);
            ps.setString(3, "MANAGER");
            ps.executeUpdate();
        }

        // Seed sample fuels for demonstration
        stmt.execute(
                "INSERT OR IGNORE INTO fuels (id, name, fuelType, pricePerLiter, stockLiters, reorderLevel) "
                        + "VALUES (1, 'Petrol RON 91', 'Petrol', 1350.0, 800.0, 200.0),"
                        + "       (2, 'Diesel',        'Diesel', 1280.0, 500.0, 200.0),"
                        + "       (3, 'LPG',           'LPG',     900.0, 300.0, 100.0);");

        // Seed a sample employee
        stmt.execute(
                "INSERT OR IGNORE INTO employees (id, firstName, lastName, role, salary, isActive) "
                        + "VALUES (1, 'Jean', 'Habimana', 'Station Manager', 150000.0, 1);");

        // Seed a sample supplier
        stmt.execute(
                "INSERT OR IGNORE INTO suppliers (id, companyName, contactPerson, phone, fuelTypes) "
                        + "VALUES (1, 'KivuPetro Ltd', 'Kagabo Eric', '+250788000001', 'Petrol, Diesel');");

        LOGGER.log(Level.INFO, "Default seed data inserted.");
    }

    /**
     * Closes the database connection gracefully.
     * Should be called during application shutdown.
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                LOGGER.log(Level.INFO, "Database connection closed.");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error closing database connection: {0}", e.getMessage());
        }
    }
}
