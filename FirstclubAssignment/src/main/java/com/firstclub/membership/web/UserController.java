package com.firstclub.membership.web;

import com.firstclub.membership.domain.Subscription;
import com.firstclub.membership.domain.User;
import com.firstclub.membership.domain.benefit.Benefit;
import com.firstclub.membership.service.BenefitService;
import com.firstclub.membership.service.CatalogService;
import com.firstclub.membership.service.OrderService;
import com.firstclub.membership.service.SubscriptionService;
import com.firstclub.membership.service.UserService;
import com.firstclub.membership.web.dto.CreateUserRequest;
import com.firstclub.membership.web.dto.PlaceOrderRequest;
import com.firstclub.membership.web.dto.QuoteRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
public class UserController {

    private static final BigDecimal DEFAULT_DELIVERY_FEE = new BigDecimal("49");

    private final UserService userService;
    private final CatalogService catalog;
    private final OrderService orders;
    private final SubscriptionService subscriptions;
    private final BenefitService benefits;

    public UserController(UserService userService, CatalogService catalog, OrderService orders,
                          SubscriptionService subscriptions, BenefitService benefits) {
        this.userService = userService;
        this.catalog = catalog;
        this.orders = orders;
        this.subscriptions = subscriptions;
        this.benefits = benefits;
    }

    @PostMapping("/users")
    public ResponseEntity<Map<String, Object>> create(@RequestBody CreateUserRequest req) {
        User u = userService.create(req.id(), req.name(), req.cohort());
        return ResponseEntity.status(HttpStatus.CREATED).body(u.toMap());
    }

    @GetMapping("/users/{id}")
    public Map<String, Object> get(@PathVariable String id) {
        User u = userService.require(id);
        Map<String, Object> view = new LinkedHashMap<>(u.toMap());
        view.put("trailingMonthSpend", catalog.snapshotOf(u).trailingMonthSpend());
        view.put("eligibleTier", catalog.highestQualifyingTier(u).map(t -> t.name()).orElse("NONE"));
        return view;
    }

    @GetMapping("/users/{id}/eligibility")
    public Map<String, Object> eligibility(@PathVariable String id) {
        User u = userService.require(id);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("snapshot", Map.of(
                "totalOrders", u.totalOrderCount(),
                "trailingMonthSpend", catalog.snapshotOf(u).trailingMonthSpend(),
                "cohort", u.cohort()));
        out.put("highestQualifyingTier", catalog.highestQualifyingTier(u).map(t -> t.toMap()).orElse(null));
        out.put("selectableTiers", catalog.listTiers().stream()
                .filter(t -> catalog.canSelect(u, t))
                .map(t -> t.name()).toList());
        return out;
    }

    @PostMapping("/users/{id}/orders")
    public ResponseEntity<Map<String, Object>> placeOrder(@PathVariable String id,
                                                          @RequestBody PlaceOrderRequest req) {
        OrderService.OrderResult r = orders.placeOrder(id, req.value());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("order", Map.of("id", r.order().id(), "value", r.order().value()));
        body.put("autoUpgradedTo", r.autoUpgraded().map(Subscription::tierId).orElse(null));
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @GetMapping("/users/{id}/membership")
    public Map<String, Object> membership(@PathVariable String id) {
        userService.require(id);
        Optional<Subscription> sub = subscriptions.currentMembership(id);
        if (sub.isEmpty()) return Map.of("active", false);
        Subscription s = sub.get();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("active", true);
        out.put("subscription", s.toMap());
        out.put("plan", catalog.requirePlan(s.planId()).toMap());
        out.put("tier", catalog.requireTier(s.tierId()).toMap());
        out.put("expiresAt", s.expiryAt().toString());
        return out;
    }

    @GetMapping("/users/{id}/benefits")
    public List<Map<String, Object>> activeBenefits(@PathVariable String id) {
        return benefits.activeBenefits(id).stream().map(Benefit::toMap).toList();
    }

    @PostMapping("/users/{id}/quote")
    public Map<String, Object> quote(@PathVariable String id, @RequestBody QuoteRequest req) {
        BigDecimal deliveryFee = req.deliveryFee() == null ? DEFAULT_DELIVERY_FEE : req.deliveryFee();
        return benefits.quoteOrder(id, req.cartValue(), req.category(), deliveryFee);
    }

    @GetMapping("/users/{id}/subscriptions")
    public List<Map<String, Object>> history(@PathVariable String id) {
        return subscriptions.history(id).stream().map(Subscription::toMap).toList();
    }
}
