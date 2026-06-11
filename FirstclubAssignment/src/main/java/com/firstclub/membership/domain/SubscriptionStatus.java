package com.firstclub.membership.domain;

import java.util.Set;

/**
 * Lifecycle states of a subscription. The {@code canTransitionTo} table makes the
 * state machine explicit so illegal transitions (e.g. reviving a cancelled sub)
 * fail fast in the service layer.
 */
public enum SubscriptionStatus {
    ACTIVE,
    CANCELLED,
    EXPIRED;

    public boolean canTransitionTo(SubscriptionStatus next) {
        return switch (this) {
            case ACTIVE -> Set.of(CANCELLED, EXPIRED).contains(next);
            case CANCELLED, EXPIRED -> false; // terminal
        };
    }
}
