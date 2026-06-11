package com.firstclub.membership.domain.benefit;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Free delivery on eligible orders. {@code minOrderValue} of zero means
 * free delivery on every order.
 */
public record FreeDeliveryBenefit(BigDecimal minOrderValue) implements Benefit {

    public FreeDeliveryBenefit {
        if (minOrderValue == null || minOrderValue.signum() < 0) {
            throw new IllegalArgumentException("minOrderValue must be >= 0");
        }
    }

    public static FreeDeliveryBenefit always() {
        return new FreeDeliveryBenefit(BigDecimal.ZERO);
    }

    public boolean isEligible(BigDecimal orderValue) {
        return orderValue.compareTo(minOrderValue) >= 0;
    }

    @Override
    public BenefitType type() {
        return BenefitType.FREE_DELIVERY;
    }

    @Override
    public String describe() {
        return minOrderValue.signum() == 0
                ? "Free delivery on all orders"
                : "Free delivery on orders above " + minOrderValue.toPlainString();
    }

    @Override
    public Map<String, Object> toMap() {
        return Map.of(
                "type", type().name(),
                "minOrderValue", minOrderValue,
                "description", describe());
    }
}
