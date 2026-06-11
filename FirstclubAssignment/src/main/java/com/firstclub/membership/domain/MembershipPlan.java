package com.firstclub.membership.domain;

import java.math.BigDecimal;
import java.util.Map;

/**
 * A purchasable plan. A plan fixes the {@link BillingCycle} and a base price;
 * the final price a user pays is a function of (plan, tier) resolved by the
 * pricing layer, keeping tier-driven price differences out of the plan entity.
 */
public record MembershipPlan(String id, String name, BillingCycle cycle, BigDecimal basePrice) {

    public MembershipPlan {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("plan id required");
        if (cycle == null) throw new IllegalArgumentException("cycle required");
        if (basePrice == null || basePrice.signum() < 0) throw new IllegalArgumentException("basePrice >= 0");
    }

    public Map<String, Object> toMap() {
        return Map.of(
                "id", id,
                "name", name,
                "cycle", cycle.name(),
                "basePrice", basePrice);
    }
}
