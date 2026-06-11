package com.firstclub.membership.service;
import org.springframework.stereotype.Service;

import com.firstclub.membership.domain.MembershipPlan;
import com.firstclub.membership.domain.Subscription;
import com.firstclub.membership.domain.SubscriptionStatus;
import com.firstclub.membership.domain.Tier;
import com.firstclub.membership.domain.User;
import com.firstclub.membership.repository.KeyedLock;
import com.firstclub.membership.repository.SubscriptionRepository;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Owns the subscription lifecycle. All multi-step, read-modify-write operations
 * run inside {@link KeyedLock#withLock} keyed on the user id, which makes the
 * critical invariants hold under concurrency:
 *
 * <ul>
 *   <li>at most one ACTIVE subscription per user (no double-subscribe race);</li>
 *   <li>tier transitions are atomic (no lost update between two upgrades);</li>
 *   <li>cancel cannot interleave with an in-flight upgrade.</li>
 * </ul>
 *
 * Locking is per-user, so different users proceed in parallel.
 */
@Service
public final class SubscriptionService {

    private final SubscriptionRepository subscriptions;
    private final CatalogService catalog;
    private final KeyedLock userLock;
    private final Clock clock;

    public SubscriptionService(SubscriptionRepository subscriptions, CatalogService catalog,
                               KeyedLock userLock, Clock clock) {
        this.subscriptions = subscriptions;
        this.catalog = catalog;
        this.userLock = userLock;
        this.clock = clock;
    }

    /** Subscribe a user to a (plan, tier). Fails if they already have an active membership. */
    public Subscription subscribe(String userId, String planId, String tierId, boolean autoRenew) {
        User user = catalog.requireUser(userId);
        MembershipPlan plan = catalog.requirePlan(planId);
        Tier tier = catalog.requireTier(tierId);

        return userLock.withLock(userId, () -> {
            Instant now = clock.instant();
            if (subscriptions.findActiveByUserId(userId, now).isPresent()) {
                throw DomainException.conflict("user already has an active subscription");
            }
            if (!catalog.canSelect(user, tier)) {
                throw DomainException.invalid(
                        "user does not qualify for tier '" + tier.name() + "' (" + tier.eligibility().describe() + ")");
            }
            Instant expiry = plan.cycle().expiryFrom(now);
            Subscription sub = new Subscription(newId(), userId, planId, tierId, now, expiry, autoRenew);
            return subscriptions.save(sub);
        });
    }

    public Subscription upgrade(String subscriptionId, String newTierId) {
        return changeTier(subscriptionId, newTierId, Direction.UP);
    }

    public Subscription downgrade(String subscriptionId, String newTierId) {
        return changeTier(subscriptionId, newTierId, Direction.DOWN);
    }

    private enum Direction { UP, DOWN }

    private Subscription changeTier(String subscriptionId, String newTierId, Direction dir) {
        Subscription existing = require(subscriptionId);
        Tier target = catalog.requireTier(newTierId);
        String userId = existing.userId();

        return userLock.withLock(userId, () -> {
            // Re-read inside the lock to avoid acting on a stale snapshot.
            Subscription sub = require(subscriptionId);
            Instant now = clock.instant();
            if (!sub.isActive(now)) {
                throw DomainException.conflict("subscription is not active");
            }
            Tier current = catalog.requireTier(sub.tierId());
            if (target.id().equals(current.id())) {
                throw DomainException.invalid("subscription is already on tier '" + target.name() + "'");
            }
            if (dir == Direction.UP) {
                if (!target.isHigherThan(current)) {
                    throw DomainException.invalid("upgrade target must be a higher tier than current");
                }
                User user = catalog.requireUser(userId);
                if (!catalog.canSelect(user, target)) {
                    throw DomainException.invalid(
                            "user does not qualify for tier '" + target.name() + "' (" + target.eligibility().describe() + ")");
                }
            } else { // DOWN
                if (target.isHigherThan(current)) {
                    throw DomainException.invalid("downgrade target must be a lower tier than current");
                }
            }
            sub.changeTier(target.id());
            return subscriptions.save(sub);
        });
    }

    public Subscription cancel(String subscriptionId) {
        Subscription existing = require(subscriptionId);
        return userLock.withLock(existing.userId(), () -> {
            Subscription sub = require(subscriptionId);
            if (sub.status() != SubscriptionStatus.ACTIVE) {
                throw DomainException.conflict("only an ACTIVE subscription can be cancelled");
            }
            sub.transitionTo(SubscriptionStatus.CANCELLED);
            return subscriptions.save(sub);
        });
    }

    /**
     * Re-evaluate the user's tier from current activity and auto-upgrade their
     * active subscription if they now qualify for a higher tier. Invoked on order
     * events. Runs under the per-user lock so it cannot race a manual change.
     * (Auto-downgrade is intentionally not applied — that would be a billing/grace
     * concern handled by a separate scheduled policy.)
     */
    public Optional<Subscription> reevaluateTier(String userId) {
        User user = catalog.requireUser(userId);
        return userLock.withLock(userId, () -> {
            Instant now = clock.instant();
            Optional<Subscription> active = subscriptions.findActiveByUserId(userId, now);
            if (active.isEmpty()) return Optional.<Subscription>empty();

            Subscription sub = active.get();
            Tier current = catalog.requireTier(sub.tierId());
            return catalog.highestQualifyingTier(user)
                    .filter(best -> best.isHigherThan(current))
                    .map(best -> {
                        sub.changeTier(best.id());
                        return subscriptions.save(sub);
                    });
        });
    }

    public Optional<Subscription> currentMembership(String userId) {
        return subscriptions.findActiveByUserId(userId, clock.instant());
    }

    public List<Subscription> history(String userId) {
        return subscriptions.findByUserId(userId);
    }

    public Subscription require(String subscriptionId) {
        return subscriptions.findById(subscriptionId)
                .orElseThrow(() -> DomainException.notFound("subscription '" + subscriptionId + "'"));
    }

    private static String newId() {
        return "sub-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
