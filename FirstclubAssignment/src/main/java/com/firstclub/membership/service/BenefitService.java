package com.firstclub.membership.service;
import org.springframework.stereotype.Service;

import com.firstclub.membership.domain.Subscription;
import com.firstclub.membership.domain.Tier;
import com.firstclub.membership.domain.benefit.Benefit;
import com.firstclub.membership.domain.benefit.DiscountBenefit;
import com.firstclub.membership.domain.benefit.FreeDeliveryBenefit;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Resolves the benefits a user currently enjoys and applies them to an order.
 * Benefit-specific behaviour is dispatched by type here — the one place that
 * knows how each perk affects a checkout — so adding a perk touches only its
 * class plus (optionally) this resolver.
 */
@Service
public final class BenefitService {

    private final SubscriptionService subscriptions;
    private final CatalogService catalog;

    public BenefitService(SubscriptionService subscriptions, CatalogService catalog) {
        this.subscriptions = subscriptions;
        this.catalog = catalog;
    }

    /** Benefits unlocked by the user's active tier (empty if no active membership). */
    public List<Benefit> activeBenefits(String userId) {
        return subscriptions.currentMembership(userId)
                .map(sub -> catalog.requireTier(sub.tierId()).benefits())
                .orElse(List.of());
    }

    /** Apply membership perks to a prospective order and return a price breakdown. */
    public Map<String, Object> quoteOrder(String userId, BigDecimal cartValue, String category,
                                           BigDecimal standardDeliveryFee) {
        Optional<Subscription> active = subscriptions.currentMembership(userId);
        List<Benefit> benefits = active
                .map(sub -> catalog.requireTier(sub.tierId()).benefits())
                .orElse(List.of());

        BigDecimal discount = BigDecimal.ZERO;
        BigDecimal deliveryFee = standardDeliveryFee;

        for (Benefit b : benefits) {
            switch (b) {
                case DiscountBenefit d -> discount = discount.add(d.discountFor(cartValue, category));
                case FreeDeliveryBenefit f -> {
                    if (f.isEligible(cartValue)) deliveryFee = BigDecimal.ZERO;
                }
                default -> { /* informational perks (early access, support) don't affect price */ }
            }
        }

        BigDecimal payable = cartValue.subtract(discount).add(deliveryFee).max(BigDecimal.ZERO);
        return Map.of(
                "membershipTier", active.map(s -> catalog.requireTier(s.tierId()).name()).orElse("NONE"),
                "cartValue", cartValue,
                "discountApplied", discount,
                "deliveryFee", deliveryFee,
                "amountPayable", payable);
    }
}
