package com.firstclub.membership.tier;

/** Qualifies when the user has placed more than {@code threshold} orders. */
public record MinOrderCountCriterion(int threshold) implements TierCriterion {

    @Override
    public boolean isSatisfiedBy(UserActivitySnapshot s) {
        return s.totalOrders() > threshold;
    }

    @Override
    public String describe() {
        return "more than " + threshold + " orders";
    }
}
