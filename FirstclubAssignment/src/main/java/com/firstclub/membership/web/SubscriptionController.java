package com.firstclub.membership.web;

import com.firstclub.membership.domain.Subscription;
import com.firstclub.membership.service.SubscriptionService;
import com.firstclub.membership.web.dto.SubscribeRequest;
import com.firstclub.membership.web.dto.TierChangeRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptions;

    public SubscriptionController(SubscriptionService subscriptions) {
        this.subscriptions = subscriptions;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> subscribe(@RequestBody SubscribeRequest req) {
        boolean autoRenew = req.autoRenew() == null || req.autoRenew();
        Subscription s = subscriptions.subscribe(req.userId(), req.planId(), req.tierId(), autoRenew);
        return ResponseEntity.status(HttpStatus.CREATED).body(s.toMap());
    }

    @GetMapping("/{id}")
    public Map<String, Object> get(@PathVariable String id) {
        return subscriptions.require(id).toMap();
    }

    @PostMapping("/{id}/upgrade")
    public Map<String, Object> upgrade(@PathVariable String id, @RequestBody TierChangeRequest req) {
        return subscriptions.upgrade(id, req.tierId()).toMap();
    }

    @PostMapping("/{id}/downgrade")
    public Map<String, Object> downgrade(@PathVariable String id, @RequestBody TierChangeRequest req) {
        return subscriptions.downgrade(id, req.tierId()).toMap();
    }

    @PostMapping("/{id}/cancel")
    public Map<String, Object> cancel(@PathVariable String id) {
        return subscriptions.cancel(id).toMap();
    }
}
