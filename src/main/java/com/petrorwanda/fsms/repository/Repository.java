package com.petrorwanda.fsms.repository;

import java.util.List;

/**
 * Repository — Generic Repository Pattern interface.
 *
 * <p>Defines the standard CRUD contract for all domain repositories.
 * Using Java generics (T) means this interface works for Fuel, Employee,
 * Sale, and Supplier without duplicating method signatures.
 *
 * <p>SOLID — Interface Segregation: each repository only exposes the
 * methods that make sense for its entity. Dependency Inversion: services
 * depend on this interface, not on concrete repository classes.
 *
 * @param <T> the domain entity type (Fuel, Employee, Sale, Supplier)
 */
public interface Repository<T> {

    /**
     * Returns all records of type T from the database.
     *
     * @return a list of all entities; empty list if none exist
     */
    List<T> findAll();

    /**
     * Finds a single entity by its primary key.
     *
     * @param id the primary key
     * @return the entity, or null if not found
     */
    T findById(int id);

    /**
     * Persists a new entity to the database.
     *
     * @param entity the entity to save
     * @return true if the insert succeeded
     */
    boolean save(T entity);

    /**
     * Updates an existing entity in the database.
     *
     * @param entity the entity with updated values (must have a valid id)
     * @return true if the update succeeded
     */
    boolean update(T entity);

    /**
     * Deletes an entity by its primary key.
     *
     * @param id the primary key of the entity to delete
     * @return true if the deletion succeeded
     */
    boolean delete(int id);
}
