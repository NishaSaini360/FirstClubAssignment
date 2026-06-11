package com.firstclub.membership.web;

import com.firstclub.membership.domain.MembershipPlan;
import com.firstclub.membership.domain.Tier;
import com.firstclub.membership.service.CatalogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** Read-only catalogue: plans, tiers, and the (plan x tier) price matrix. */
@RestController
public class CatalogController {

    private final CatalogService catalog;

    public CatalogController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of("status", "UP");
    }

    @GetMapping("/plans")
    public List<Map<String, Object>> plans() {
        return catalog.listPlans().stream().map(MembershipPlan::toMap).toList();
    }

    @GetMapping("/tiers")
    public List<Map<String, Object>> tiers() {
        return catalog.listTiers().stream().map(Tier::toMap).toList();
    }

    @GetMapping("/pricing")
    public List<Map<String, Object>> pricing() {
        return catalog.priceMatrix();
    }
}
