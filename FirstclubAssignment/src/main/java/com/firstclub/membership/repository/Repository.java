package com.firstclub.membership.repository;

import java.util.List;
import java.util.Optional;

/**
 * Persistence abstraction. The service layer depends only on this interface, so
 * the in-memory maps used for the demo can be swapped for JPA/JDBC/ClickHouse
 * implementations without touching business logic.
 */
public interface Repository<ID, T> {
    Optional<T> findById(ID id);
    List<T> findAll();
    T save(T entity);
}
