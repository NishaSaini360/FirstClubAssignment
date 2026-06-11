package com.firstclub.membership.config;

import com.firstclub.membership.repository.KeyedLock;
import com.firstclub.membership.service.PricingStrategy;
import com.firstclub.membership.tier.TierEvaluator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.Map;

/**
 * Declares the framework-free collaborators that aren't component-scanned because
 * they need explicit construction (a configured pricing map, the system clock).
 * Services and repositories are wired by component scanning + constructor
 * injection; this is the Spring equivalent of the old manual composition root,
 * limited to just the objects that can't be auto-detected.
 */
@Configuration
public class AppConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public KeyedLock userLock() {
        return new KeyedLock();
    }

    @Bean
    public TierEvaluator tierEvaluator() {
        return new TierEvaluator();
    }

    @Bean
    public PricingStrategy pricingStrategy() {
        return new PricingStrategy.TierMultiplierPricing(Map.of(
                SeedData.TIER_SILVER, BigDecimal.ONE,
                SeedData.TIER_GOLD, new BigDecimal("1.5"),
                SeedData.TIER_PLATINUM, new BigDecimal("2.0")));
    }
}
