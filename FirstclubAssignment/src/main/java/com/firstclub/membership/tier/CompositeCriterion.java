package com.firstclub.membership.tier;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Combines child criteria with a boolean operator. This is what lets a tier be
 * configured with arbitrarily rich qualification logic — e.g.
 * {@code (orders > 25 OR monthlySpend >= 10000) AND cohort in {PRIME}} — purely
 * from configuration, with no bespoke service code.
 */
public record CompositeCriterion(Op op, List<TierCriterion> children) implements TierCriterion {

    public enum Op { AND, OR }

    public CompositeCriterion {
        if (children == null || children.isEmpty()) {
            throw new IllegalArgumentException("composite needs at least one child");
        }
        children = List.copyOf(children);
    }

    public static CompositeCriterion and(TierCriterion... c) {
        return new CompositeCriterion(Op.AND, List.of(c));
    }

    public static CompositeCriterion or(TierCriterion... c) {
        return new CompositeCriterion(Op.OR, List.of(c));
    }

    @Override
    public boolean isSatisfiedBy(UserActivitySnapshot s) {
        return op == Op.AND
                ? children.stream().allMatch(c -> c.isSatisfiedBy(s))
                : children.stream().anyMatch(c -> c.isSatisfiedBy(s));
    }

    @Override
    public String describe() {
        String joiner = op == Op.AND ? " AND " : " OR ";
        return "(" + children.stream().map(TierCriterion::describe).collect(Collectors.joining(joiner)) + ")";
    }
}
