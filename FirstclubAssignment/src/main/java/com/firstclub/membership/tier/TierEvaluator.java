package com.firstclub.membership.tier;

import com.firstclub.membership.domain.Tier;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Pure, stateless resolver: given a user's activity, find the best tier they
 * qualify for. Kept free of repositories/IO so it is deterministic and unit-
 * testable, and so the same logic can run on order events, on renewal, or on a
 * nightly batch.
 */
public final class TierEvaluator {

    /** Highest-rank tier whose criteria the snapshot satisfies. */
    public Optional<Tier> highestQualifyingTier(UserActivitySnapshot snapshot, List<Tier> tiers) {
        return tiers.stream()
                .filter(t -> t.isQualified(snapshot))
                .max(Comparator.comparingInt(Tier::rank));
    }

    /**
     * Whether {@code target} is reachable for the given snapshot — i.e. the user
     * may explicitly subscribe to it. A user may pick any tier at or below the
     * highest they qualify for.
     */
    public boolean canSelect(Tier target, UserActivitySnapshot snapshot, List<Tier> tiers) {
        return highestQualifyingTier(snapshot, tiers)
                .map(best -> best.rank() >= target.rank())
                .orElse(false);
    }
}
