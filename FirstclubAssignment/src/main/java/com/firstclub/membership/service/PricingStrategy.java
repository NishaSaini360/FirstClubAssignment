package com.firstclub.membership.service;

import com.firstclub.membership.domain.MembershipPlan;
import com.firstclub.membership.domain.Tier;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * Strategy for computing the price of a (plan, tier) pair. Isolating pricing
 * behind an interface lets us swap promotional pricing, regional pricing, or
 * coupon logic in without touching subscription flows.
 */
public interface PricingStrategy {

    BigDecimal priceFor(MembershipPlan plan, Tier tier);

    /**
     * Default: base plan price scaled by a per-tier multiplier (Silver=1.0,
     * Gold/Platinum richer). Unknown tiers fall back to 1.0.
     */
    final class TierMultiplierPricing implements PricingStrategy {
        private final Map<String, BigDecimal> multiplierByTierId;

        public TierMultiplierPricing(Map<String, BigDecimal> multiplierByTierId) {
            this.multiplierByTierId = Map.copyOf(multiplierByTierId);
        }

        @Override
        public BigDecimal priceFor(MembershipPlan plan, Tier tier) {
            BigDecimal mult = multiplierByTierId.getOrDefault(tier.id(), BigDecimal.ONE);
            return plan.basePrice().multiply(mult).setScale(2, RoundingMode.HALF_UP);
        }
    }
}
