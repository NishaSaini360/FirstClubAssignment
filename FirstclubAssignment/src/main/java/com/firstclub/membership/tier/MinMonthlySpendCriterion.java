package com.firstclub.membership.tier;

import java.math.BigDecimal;

/** Qualifies when trailing 30-day spend is at least {@code minSpend}. */
public record MinMonthlySpendCriterion(BigDecimal minSpend) implements TierCriterion {

    public MinMonthlySpendCriterion {
        if (minSpend == null || minSpend.signum() < 0) {
            throw new IllegalArgumentException("minSpend must be >= 0");
        }
    }

    @Override
    public boolean isSatisfiedBy(UserActivitySnapshot s) {
        return s.trailingMonthSpend().compareTo(minSpend) >= 0;
    }

    @Override
    public String describe() {
        return "monthly spend of at least " + minSpend.toPlainString();
    }
}
