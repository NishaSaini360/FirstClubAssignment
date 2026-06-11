package com.firstclub.membership.domain;

import java.time.Instant;
import java.util.Map;

/**
 * A user's membership instance: which plan + tier, its status and expiry.
 *
 * <p>Mutating fields are {@code volatile} for safe publication, and every mutation
 * bumps {@link #version()} — the optimistic-concurrency token the repository uses
 * to reject writes based on a stale read (lost-update protection). All multi-step
 * mutations are additionally serialized per-user in the service layer.
 */
public final class Subscription {

    private final String id;
    private final String userId;
    private volatile String planId;
    private volatile String tierId;
    private volatile SubscriptionStatus status;
    private final Instant startAt;
    private volatile Instant expiryAt;
    private volatile boolean autoRenew;
    private volatile long version;

    public Subscription(String id, String userId, String planId, String tierId,
                        Instant startAt, Instant expiryAt, boolean autoRenew) {
        this.id = id;
        this.userId = userId;
        this.planId = planId;
        this.tierId = tierId;
        this.status = SubscriptionStatus.ACTIVE;
        this.startAt = startAt;
        this.expiryAt = expiryAt;
        this.autoRenew = autoRenew;
        this.version = 0L;
    }

    public String id() { return id; }
    public String userId() { return userId; }
    public String planId() { return planId; }
    public String tierId() { return tierId; }
    public SubscriptionStatus status() { return status; }
    public Instant startAt() { return startAt; }
    public Instant expiryAt() { return expiryAt; }
    public boolean autoRenew() { return autoRenew; }
    public long version() { return version; }

    /** Status accounting for lazy expiry against the supplied clock. */
    public SubscriptionStatus effectiveStatus(Instant now) {
        if (status == SubscriptionStatus.ACTIVE && !now.isBefore(expiryAt)) {
            return SubscriptionStatus.EXPIRED;
        }
        return status;
    }

    public boolean isActive(Instant now) {
        return effectiveStatus(now) == SubscriptionStatus.ACTIVE;
    }

    // --- mutations (only invoked while holding the per-user lock) ---

    public void changePlanAndTier(String planId, String tierId, Instant newExpiry) {
        this.planId = planId;
        this.tierId = tierId;
        this.expiryAt = newExpiry;
        this.version++;
    }

    public void changeTier(String tierId) {
        this.tierId = tierId;
        this.version++;
    }

    public void transitionTo(SubscriptionStatus next) {
        if (!status.canTransitionTo(next)) {
            throw new IllegalStateException("illegal transition " + status + " -> " + next);
        }
        this.status = next;
        this.version++;
    }

    public void renew(Instant newExpiry) {
        if (status != SubscriptionStatus.ACTIVE) {
            throw new IllegalStateException("can only renew an ACTIVE subscription");
        }
        this.expiryAt = newExpiry;
        this.version++;
    }

    public Map<String, Object> toMap() {
        return Map.of(
                "id", id,
                "userId", userId,
                "planId", planId,
                "tierId", tierId,
                "status", status.name(),
                "startAt", startAt.toString(),
                "expiryAt", expiryAt.toString(),
                "autoRenew", autoRenew,
                "version", version);
    }
}
