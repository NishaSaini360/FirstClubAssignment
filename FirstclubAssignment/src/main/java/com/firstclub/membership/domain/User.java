package com.firstclub.membership.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * A platform user. Holds the order history that feeds tier evaluation.
 *
 * <p>The order list is a {@link CopyOnWriteArrayList} so reads (tier evaluation)
 * never block writes (order ingestion) and the entity is safe to share across
 * request threads without external locking on the collection itself.
 */
public final class User {

    private final String id;
    private final String name;
    private volatile String cohort;
    private final List<Order> orders = new CopyOnWriteArrayList<>();

    public User(String id, String name, String cohort) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("user id required");
        this.id = id;
        this.name = name;
        this.cohort = cohort == null ? "DEFAULT" : cohort;
    }

    public String id() { return id; }
    public String name() { return name; }
    public String cohort() { return cohort; }
    public void setCohort(String cohort) { this.cohort = cohort; }

    public void addOrder(Order order) {
        orders.add(order);
    }

    public int totalOrderCount() {
        return orders.size();
    }

    /** Sum of order values placed on/after {@code since}. */
    public BigDecimal orderValueSince(Instant since) {
        return orders.stream()
                .filter(o -> !o.placedAt().isBefore(since))
                .map(Order::value)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Rolling 30-day spend, used as the "order value in a month" signal. */
    public BigDecimal trailingMonthOrderValue(Instant now) {
        return orderValueSince(now.minus(30, ChronoUnit.DAYS));
    }

    public List<Order> orders() {
        return List.copyOf(orders);
    }

    public Map<String, Object> toMap() {
        return Map.of(
                "id", id,
                "name", name,
                "cohort", cohort,
                "totalOrders", totalOrderCount());
    }
}
