package com.firstclub.membership.config;

import com.firstclub.membership.domain.BillingCycle;
import com.firstclub.membership.domain.MembershipPlan;
import com.firstclub.membership.domain.Tier;
import com.firstclub.membership.domain.benefit.DiscountBenefit;
import com.firstclub.membership.domain.benefit.EarlyAccessBenefit;
import com.firstclub.membership.domain.benefit.ExclusiveDealsBenefit;
import com.firstclub.membership.domain.benefit.FreeDeliveryBenefit;
import com.firstclub.membership.domain.benefit.PrioritySupportBenefit;
import com.firstclub.membership.repository.PlanRepository;
import com.firstclub.membership.repository.TierRepository;
import com.firstclub.membership.tier.CohortCriterion;
import com.firstclub.membership.tier.CompositeCriterion;
import com.firstclub.membership.tier.MinMonthlySpendCriterion;
import com.firstclub.membership.tier.MinOrderCountCriterion;
import com.firstclub.membership.tier.TierCriterion;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Set;

/**
 * Seeds the demo catalogue. Everything here is data: tiers, their qualification
 * rules, and their benefit bundles are all configured, not coded into services —
 * adding a tier or perk is an edit to this file (or a future admin API), nothing
 * more. Tier IDs are stable identifiers used across the system.
 */
public final class SeedData {

    public static final String PLAN_MONTHLY = "plan-monthly";
    public static final String PLAN_QUARTERLY = "plan-quarterly";
    public static final String PLAN_YEARLY = "plan-yearly";

    public static final String TIER_SILVER = "tier-silver";
    public static final String TIER_GOLD = "tier-gold";
    public static final String TIER_PLATINUM = "tier-platinum";

    private SeedData() {}

    public static void seed(PlanRepository plans, TierRepository tiers) {
        plans.save(new MembershipPlan(PLAN_MONTHLY, "Monthly", BillingCycle.MONTHLY, new BigDecimal("199.00")));
        plans.save(new MembershipPlan(PLAN_QUARTERLY, "Quarterly", BillingCycle.QUARTERLY, new BigDecimal("499.00")));
        plans.save(new MembershipPlan(PLAN_YEARLY, "Yearly", BillingCycle.YEARLY, new BigDecimal("1499.00")));

        // SILVER — base tier, everyone qualifies.
        tiers.save(new Tier(TIER_SILVER, "Silver", 1, TierCriterion.ALWAYS, List.of(
                new FreeDeliveryBenefit(new BigDecimal("499")),
                DiscountBenefit.ofPercent(5),
                new ExclusiveDealsBenefit(2))));

        // GOLD — more than 5 orders OR >= 5000 monthly spend.
        TierCriterion goldRule = CompositeCriterion.or(
                new MinOrderCountCriterion(5),
                new MinMonthlySpendCriterion(new BigDecimal("5000")));
        tiers.save(new Tier(TIER_GOLD, "Gold", 2, goldRule, List.of(
                FreeDeliveryBenefit.always(),
                DiscountBenefit.ofPercent(10),
                new ExclusiveDealsBenefit(5),
                new EarlyAccessBenefit(Duration.ofHours(24)))));

        // PLATINUM — (more than 25 orders AND >= 10000 monthly spend) OR PRIME cohort.
        TierCriterion platinumRule = CompositeCriterion.or(
                CompositeCriterion.and(
                        new MinOrderCountCriterion(25),
                        new MinMonthlySpendCriterion(new BigDecimal("10000"))),
                new CohortCriterion(Set.of("PRIME")));
        tiers.save(new Tier(TIER_PLATINUM, "Platinum", 3, platinumRule, List.of(
                FreeDeliveryBenefit.always(),
                DiscountBenefit.ofPercent(15),
                new ExclusiveDealsBenefit(10),
                new EarlyAccessBenefit(Duration.ofHours(48)),
                new PrioritySupportBenefit(15))));
    }
}
