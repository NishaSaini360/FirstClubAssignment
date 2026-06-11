package com.firstclub.membership.config;

import com.firstclub.membership.repository.PlanRepository;
import com.firstclub.membership.repository.TierRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Populates the in-memory plan/tier catalogue once the context is up. Swapping to
 * a real datastore later means this either becomes a Flyway migration or simply
 * goes away (the rows already exist).
 */
@Component
public class CatalogSeeder implements ApplicationRunner {

    private final PlanRepository plans;
    private final TierRepository tiers;

    public CatalogSeeder(PlanRepository plans, TierRepository tiers) {
        this.plans = plans;
        this.tiers = tiers;
    }

    @Override
    public void run(ApplicationArguments args) {
        SeedData.seed(plans, tiers);
    }
}
