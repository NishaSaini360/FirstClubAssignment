package com.firstclub.membership;

import com.firstclub.membership.config.SeedData;
import com.firstclub.membership.service.DomainException;
import com.firstclub.membership.service.SubscriptionService;
import com.firstclub.membership.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Verifies the core concurrency invariant against the real, Spring-wired services:
 * many threads racing to subscribe the same user must yield exactly one ACTIVE
 * subscription. The catalogue is seeded by {@code CatalogSeeder} at context start.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class SubscriptionConcurrencyTest {

    @Autowired SubscriptionService subscriptions;
    @Autowired UserService users;

    @Test
    void onlyOneActiveSubscriptionSurvivesARace() throws InterruptedException {
        users.create("race-user", "Racer", "DEFAULT");

        int threads = 50;
        AtomicInteger success = new AtomicInteger();
        AtomicInteger conflict = new AtomicInteger();

        ExecutorService pool = Executors.newFixedThreadPool(16);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                try {
                    start.await();
                    subscriptions.subscribe("race-user", SeedData.PLAN_MONTHLY, SeedData.TIER_SILVER, true);
                    success.incrementAndGet();
                } catch (DomainException e) {
                    conflict.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }
        start.countDown();
        done.await();
        pool.shutdown();

        long active = subscriptions.history("race-user").stream()
                .filter(s -> s.status().name().equals("ACTIVE")).count();

        assertEquals(1, success.get(), "exactly one subscribe should win");
        assertEquals(threads - 1, conflict.get(), "the rest should get 409 conflicts");
        assertEquals(1, active, "user must end with a single active subscription");
    }
}
