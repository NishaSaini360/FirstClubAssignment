package com.firstclub.membership.service;
import org.springframework.stereotype.Service;

import com.firstclub.membership.domain.Order;
import com.firstclub.membership.domain.Subscription;
import com.firstclub.membership.domain.User;
import com.firstclub.membership.repository.UserRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.Optional;
import java.util.UUID;

/**
 * Ingests orders (the activity signal) and asks the subscription service to
 * re-evaluate the user's tier afterwards. This is the event hook through which
 * "users move through tiers based on criteria" actually happens.
 */
@Service
public final class OrderService {

    private final UserRepository users;
    private final SubscriptionService subscriptions;
    private final Clock clock;

    public OrderService(UserRepository users, SubscriptionService subscriptions, Clock clock) {
        this.users = users;
        this.subscriptions = subscriptions;
        this.clock = clock;
    }

    public record OrderResult(Order order, Optional<Subscription> autoUpgraded) {}

    public OrderResult placeOrder(String userId, BigDecimal value) {
        User user = users.findById(userId)
                .orElseThrow(() -> DomainException.notFound("user '" + userId + "'"));
        Order order = new Order("ord-" + UUID.randomUUID().toString().substring(0, 8), value, clock.instant());
        user.addOrder(order);
        Optional<Subscription> upgraded = subscriptions.reevaluateTier(userId);
        return new OrderResult(order, upgraded);
    }
}
