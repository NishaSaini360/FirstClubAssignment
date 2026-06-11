package com.firstclub.membership.service;
import org.springframework.stereotype.Service;

import com.firstclub.membership.domain.MembershipPlan;
import com.firstclub.membership.domain.Tier;
import com.firstclub.membership.domain.User;
import com.firstclub.membership.repository.PlanRepository;
import com.firstclub.membership.repository.TierRepository;
import com.firstclub.membership.repository.UserRepository;
import com.firstclub.membership.tier.TierEvaluator;
import com.firstclub.membership.tier.UserActivitySnapshot;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Read-side service: exposes the plan/tier catalogue, resolves prices, and tells
 * a user which tiers they currently qualify for. Centralising snapshot
 * construction here keeps the "User -> activity signals" mapping in one place.
 */
@Service
public final class CatalogService {

    private final PlanRepository plans;
    private final TierRepository tiers;
    private final UserRepository users;
    private final PricingStrategy pricing;
    private final TierEvaluator evaluator;
    private final Clock clock;

    public CatalogService(PlanRepository plans, TierRepository tiers, UserRepository users,
                          PricingStrategy pricing, TierEvaluator evaluator, Clock clock) {
        this.plans = plans;
        this.tiers = tiers;
        this.users = users;
        this.pricing = pricing;
        this.evaluator = evaluator;
        this.clock = clock;
    }

    public List<MembershipPlan> listPlans() {
        return plans.findAll();
    }

    public List<Tier> listTiers() {
        return tiers.findAll();
    }

    public MembershipPlan requirePlan(String planId) {
        return plans.findById(planId).orElseThrow(() -> DomainException.notFound("plan '" + planId + "'"));
    }

    public Tier requireTier(String tierId) {
        return tiers.findById(tierId).orElseThrow(() -> DomainException.notFound("tier '" + tierId + "'"));
    }

    public User requireUser(String userId) {
        return users.findById(userId).orElseThrow(() -> DomainException.notFound("user '" + userId + "'"));
    }

    public BigDecimal priceFor(MembershipPlan plan, Tier tier) {
        return pricing.priceFor(plan, tier);
    }

    public UserActivitySnapshot snapshotOf(User user) {
        return new UserActivitySnapshot(
                user.totalOrderCount(),
                user.trailingMonthOrderValue(clock.instant()),
                user.cohort());
    }

    public Optional<Tier> highestQualifyingTier(User user) {
        return evaluator.highestQualifyingTier(snapshotOf(user), tiers.findAll());
    }

    /** True if the user may explicitly subscribe to {@code tier}. */
    public boolean canSelect(User user, Tier tier) {
        return evaluator.canSelect(tier, snapshotOf(user), tiers.findAll());
    }

    /** A pricing matrix view: every (plan x tier) with its computed price. */
    public List<Map<String, Object>> priceMatrix() {
        return plans.findAll().stream()
                .map(plan -> Map.<String, Object>of(
                        "plan", plan.toMap(),
                        "tierPrices", tiers.findAll().stream()
                                .map(tier -> Map.<String, Object>of(
                                        "tierId", tier.id(),
                                        "tierName", tier.name(),
                                        "price", priceFor(plan, tier)))
                                .toList()))
                .toList();
    }
}
