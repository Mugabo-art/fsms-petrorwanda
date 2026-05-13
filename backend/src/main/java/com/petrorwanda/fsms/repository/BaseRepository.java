package com.petrorwanda.fsms.repository;

import com.petrorwanda.fsms.database.DatabaseManager;

import java.sql.Connection;
import java.util.logging.Logger;

/**
 * BaseRepository — Abstract base class for all repositories.
 *
 * <p>Applies the DRY (Don't Repeat Yourself) principle: the database
 * connection and the logger are declared ONCE here, and all four
 * concrete repositories inherit them automatically.
 *
 * <p>Without this class, every repository would repeat:
 *   {@code protected final Connection connection = ...}
 *   {@code protected static final Logger LOGGER = ...}
 * That duplication is exactly what the Repository Pattern and DRY prevent.
 *
 * <p>Design Pattern: Repository (Data Access)
 * SOLID — Open/Closed: extend this class to add new repositories;
 * never modify it.
 *
 * @param <T> the domain entity type handled by the subclass
 */
public abstract class BaseRepository<T> implements Repository<T> {

    /** Shared database connection — obtained from the Singleton DatabaseManager. */
    protected final Connection connection;

    /**
     * Logger named after the concrete subclass for precise log tracing.
     * Using getClass().getName() means FuelRepository logs show
     * "com.petrorwanda.fsms.repository.FuelRepository", not "BaseRepository".
     */
    protected final Logger logger;

    /**
     * Constructor — retrieves the singleton DB connection and initialises
     * the class-specific logger. Called automatically by every subclass.
     */
    protected BaseRepository() {
        // Obtain the single shared connection from the Singleton
        this.connection = DatabaseManager.getInstance().getConnection();
        // Logger name reflects the concrete subclass, not this abstract class
        this.logger = Logger.getLogger(getClass().getName());
    }
}
