package com.firstclub.membership.domain.benefit;

/**
 * Catalogue of benefit kinds the platform understands.
 * Adding a new perk = add an enum constant + a {@link Benefit} implementation.
 */
public enum BenefitType {
    FREE_DELIVERY,
    PERCENTAGE_DISCOUNT,
    EARLY_ACCESS,
    EXCLUSIVE_DEALS,
    PRIORITY_SUPPORT
}
