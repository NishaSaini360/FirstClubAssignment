package com.firstclub.membership.domain.benefit;

import java.time.Duration;
import java.util.Map;

/** Early access to sales/drops, {@code window} ahead of the public. */
public record EarlyAccessBenefit(Duration window) implements Benefit {

    public EarlyAccessBenefit {
        if (window == null || window.isNegative()) {
            throw new IllegalArgumentException("window must be >= 0");
        }
    }

    @Override
    public BenefitType type() {
        return BenefitType.EARLY_ACCESS;
    }

    @Override
    public String describe() {
        return "Early access to sales " + window.toHours() + "h before everyone else";
    }

    @Override
    public Map<String, Object> toMap() {
        return Map.of(
                "type", type().name(),
                "windowHours", window.toHours(),
                "description", describe());
    }
}
