package com.firstclub.membership.tier;

/**
 * A single, composable rule deciding whether a user qualifies for a tier.
 *
 * <p>Implementations are pure functions of a {@link UserActivitySnapshot}, which
 * keeps them stateless and thread-safe. Tiers are configured with a criterion
 * tree (see {@link CompositeCriterion}), so qualification logic is data, not code
 * branches scattered across services — the core extensibility requirement.
 */
@FunctionalInterface
public interface TierCriterion {

    boolean isSatisfiedBy(UserActivitySnapshot snapshot);

    /** Customer-facing explanation of the requirement. */
    default String describe() {
        return "custom rule";
    }

    TierCriterion ALWAYS = new TierCriterion() {
        @Override public boolean isSatisfiedBy(UserActivitySnapshot s) { return true; }
        @Override public String describe() { return "no requirements"; }
    };
}
