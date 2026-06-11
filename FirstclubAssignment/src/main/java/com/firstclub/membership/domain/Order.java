package com.firstclub.membership.domain;

import java.math.BigDecimal;
import java.time.Instant;

/** A completed order. Order history is the raw input to tier evaluation. */
public record Order(String id, BigDecimal value, Instant placedAt) {

    public Order {
        if (value == null || value.signum() < 0) throw new IllegalArgumentException("order value >= 0");
        if (placedAt == null) placedAt = Instant.now();
    }
}
