package com.firstclub.membership.repository;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * Provides one lock per key so that operations on the <em>same</em> entity (e.g.
 * one user's subscription) serialize, while operations on different entities run
 * fully in parallel. This is the workhorse for the system's read-modify-write
 * invariants (no duplicate active subscription, atomic tier transitions) without
 * a single global lock that would throttle throughput.
 */
public final class KeyedLock {

    private final ConcurrentHashMap<String, ReentrantLock> locks = new ConcurrentHashMap<>();

    private ReentrantLock lockFor(String key) {
        return locks.computeIfAbsent(key, k -> new ReentrantLock());
    }

    /** Run {@code action} while holding the lock for {@code key}. */
    public <T> T withLock(String key, Supplier<T> action) {
        ReentrantLock lock = lockFor(key);
        lock.lock();
        try {
            return action.get();
        } finally {
            lock.unlock();
        }
    }

    public void withLock(String key, Runnable action) {
        withLock(key, () -> {
            action.run();
            return null;
        });
    }
}
