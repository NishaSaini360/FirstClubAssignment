package com.firstclub.membership.domain;

import com.firstclub.membership.domain.benefit.Benefit;
import com.firstclub.membership.tier.TierCriterion;
import com.firstclub.membership.tier.UserActivitySnapshot;

import java.util.List;
import java.util.Map;

/**
 * A membership tier (e.g. Silver, Gold, Platinum).
 *
 * <p>Tiers are pure configuration: a {@code rank} for ordering, a
 * {@link TierCriterion} tree describing how a user qualifies, and a list of
 * {@link Benefit}s unlocked. New tiers are added by registering another instance —
 * no enum edits, no service changes.
 */
public record Tier(String id, String name, int rank, TierCriterion eligibility, List<Benefit> benefits) {

    public Tier {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("tier id required");
        if (eligibility == null) eligibility = TierCriterion.ALWAYS;
        benefits = benefits == null ? List.of() : List.copyOf(benefits);
    }

    public boolean isQualified(UserActivitySnapshot snapshot) {
        return eligibility.isSatisfiedBy(snapshot);
    }

    public boolean isHigherThan(Tier other) {
        return this.rank > other.rank;
    }

    public Map<String, Object> toMap() {
        return Map.of(
                "id", id,
                "name", name,
                "rank", rank,
                "requirements", eligibility.describe(),
                "benefits", benefits.stream().map(Benefit::toMap).toList());
    }
}
