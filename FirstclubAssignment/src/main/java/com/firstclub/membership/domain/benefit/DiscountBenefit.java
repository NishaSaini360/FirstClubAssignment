package com.firstclub.membership.domain.benefit;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

/**
 * Extra X% discount, optionally scoped to specific categories.
 * An empty {@code categories} list means the discount applies platform-wide.
 */
public record DiscountBenefit(BigDecimal percentage, List<String> categories) implements Benefit {

    public DiscountBenefit {
        if (percentage == null || percentage.signum() < 0 || percentage.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("discount percentage must be in [0,100]");
        }
        categories = categories == null ? List.of() : List.copyOf(categories);
    }

    public static DiscountBenefit ofPercent(double pct) {
        return new DiscountBenefit(BigDecimal.valueOf(pct), List.of());
    }

    public boolean appliesTo(String category) {
        return categories.isEmpty() || categories.contains(category);
    }

    /** Discount amount this benefit yields for an order line of the given value. */
    public BigDecimal discountFor(BigDecimal lineValue, String category) {
        if (!appliesTo(category)) return BigDecimal.ZERO;
        return lineValue.multiply(percentage)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    @Override
    public BenefitType type() {
        return BenefitType.PERCENTAGE_DISCOUNT;
    }

    @Override
    public String describe() {
        String scope = categories.isEmpty() ? "all items" : String.join(", ", categories);
        return percentage.stripTrailingZeros().toPlainString() + "% off on " + scope;
    }

    @Override
    public Map<String, Object> toMap() {
        return Map.of(
                "type", type().name(),
                "percentage", percentage,
                "categories", categories,
                "description", describe());
    }
}
