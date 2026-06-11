package com.firstclub.membership.repository;
import org.springframework.stereotype.Repository;

import com.firstclub.membership.domain.Tier;

import java.util.Comparator;
import java.util.List;

/** Read-mostly catalogue of {@link Tier}s, returned ordered by rank ascending. */
@Repository
public final class TierRepository extends InMemoryRepository<Tier> {
    @Override
    protected String idOf(Tier tier) {
        return tier.id();
    }

    @Override
    public List<Tier> findAll() {
        return super.findAll().stream()
                .sorted(Comparator.comparingInt(Tier::rank))
                .toList();
    }
}
