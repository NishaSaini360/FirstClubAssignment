package com.firstclub.membership.tier;

import java.math.BigDecimal;

/**
 * Immutable snapshot of the signals tier rules evaluate against. Decoupling the
 * snapshot from {@code User} means new signals can be added here without criteria
 * reaching into the user aggregate, and makes criteria trivially unit-testable.
 */
public record UserActivitySnapshot(int totalOrders, BigDecimal trailingMonthSpend, String cohort) {

    public UserActivitySnapshot {
        if (trailingMonthSpend == null) trailingMonthSpend = BigDecimal.ZERO;
        if (cohort == null) cohort = "DEFAULT";
    }
}
