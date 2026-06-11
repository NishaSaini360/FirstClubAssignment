package com.firstclub.membership.repository;
import org.springframework.stereotype.Repository;

import com.firstclub.membership.domain.MembershipPlan;

/** Read-mostly catalogue of {@link MembershipPlan}s. */
@Repository
public final class PlanRepository extends InMemoryRepository<MembershipPlan> {
    @Override
    protected String idOf(MembershipPlan plan) {
        return plan.id();
    }
}
