package com.firstclub.membership.repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe in-memory base repository. Storage is a {@link ConcurrentHashMap},
 * so concurrent reads/writes across different keys are lock-free.
 */
public abstract class InMemoryRepository<T> implements Repository<String, T> {

    protected final ConcurrentHashMap<String, T> store = new ConcurrentHashMap<>();

    protected abstract String idOf(T entity);

    @Override
    public Optional<T> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public T save(T entity) {
        store.put(idOf(entity), entity);
        return entity;
    }
}
