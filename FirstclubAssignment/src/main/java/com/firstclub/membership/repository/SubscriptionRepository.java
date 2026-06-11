package com.firstclub.membership.repository;
import org.springframework.stereotype.Repository;

import com.firstclub.membership.domain.Subscription;
import com.firstclub.membership.domain.SubscriptionStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Repository for {@link Subscription}s with a secondary lookup by user.
 *
 * <p>Note: the "one active subscription per user" invariant is enforced in the
 * service while holding the per-user lock; this repo only provides the queries.
 */
@Repository
public final class SubscriptionRepository extends InMemoryRepository<Subscription> {

    @Override
    protected String idOf(Subscription s) {
        return s.id();
    }

    public List<Subscription> findByUserId(String userId) {
        return store.values().stream()
                .filter(s -> s.userId().equals(userId))
                .toList();
    }

    /** The user's current non-terminal subscription, if any (evaluated at {@code now}). */
    public Optional<Subscription> findActiveByUserId(String userId, Instant now) {
        return store.values().stream()
                .filter(s -> s.userId().equals(userId))
                .filter(s -> s.effectiveStatus(now) == SubscriptionStatus.ACTIVE)
                .findFirst();
    }
}
