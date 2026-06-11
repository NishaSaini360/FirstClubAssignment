package com.firstclub.membership.domain.benefit;

import java.util.Map;

/** Access to exclusive deals and member-only coupons. */
public record ExclusiveDealsBenefit(int monthlyCouponQuota) implements Benefit {

    public ExclusiveDealsBenefit {
        if (monthlyCouponQuota < 0) {
            throw new IllegalArgumentException("monthlyCouponQuota must be >= 0");
        }
    }

    @Override
    public BenefitType type() {
        return BenefitType.EXCLUSIVE_DEALS;
    }

    @Override
    public String describe() {
        return "Exclusive deals + " + monthlyCouponQuota + " member-only coupons / month";
    }

    @Override
    public Map<String, Object> toMap() {
        return Map.of(
                "type", type().name(),
                "monthlyCouponQuota", monthlyCouponQuota,
                "description", describe());
    }
}
