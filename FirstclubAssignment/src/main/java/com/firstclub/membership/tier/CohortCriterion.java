package com.firstclub.membership.tier;

import java.util.Set;

/** Qualifies when the user belongs to one of the allowed cohorts. */
public record CohortCriterion(Set<String> allowedCohorts) implements TierCriterion {

    public CohortCriterion {
        if (allowedCohorts == null || allowedCohorts.isEmpty()) {
            throw new IllegalArgumentException("allowedCohorts must be non-empty");
        }
        allowedCohorts = Set.copyOf(allowedCohorts);
    }

    @Override
    public boolean isSatisfiedBy(UserActivitySnapshot s) {
        return allowedCohorts.contains(s.cohort());
    }

    @Override
    public String describe() {
        return "membership in cohort " + allowedCohorts;
    }
}
