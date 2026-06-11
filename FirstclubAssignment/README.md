# FirstClub — Membership Program (Spring Boot)

Java 21 + Spring Boot 3.3, Maven, in-memory persistence. Subscription memberships
with configurable, criteria-driven tiers and benefits, exposed as a REST API.

## Run

```bash
mvn spring-boot:run          # starts on http://localhost:8080
mvn test                     # runs the concurrency invariant test
mvn clean package            # builds an executable jar in target/
java -jar target/membership-1.0.0.jar
```

Requires JDK 21+ and Maven 3.9+ with internet access on first build (to fetch
Spring dependencies from Maven Central).

## Layout

```
config/   AppConfig (@Bean: Clock, KeyedLock, PricingStrategy, TierEvaluator)
          CatalogSeeder (ApplicationRunner seeds plans/tiers at startup)
          SeedData (the catalogue definition — tiers, criteria, benefits as data)
web/      CatalogController · UserController · SubscriptionController
          GlobalExceptionHandler (@RestControllerAdvice)
          dto/ (request records)
service/  @Service: User/Catalog/Subscription/Order/Benefit · PricingStrategy · DomainException
tier/     TierCriterion (+Composite) · TierEvaluator · *Criterion   (framework-free)
domain/   Tier · MembershipPlan · Subscription · User · Order · benefit/*  (framework-free)
repository/ @Repository in-memory stores · Repository<ID,T> · KeyedLock
```

The domain, tier rules, and benefits carry **no Spring annotations** — framework
concerns live only in `web/`, `config/`, and the `@Service`/`@Repository`
stereotypes. The business logic is identical to the plain-JDK build and is
independently compilable.


## Design highlights

- **Configurable benefits** — `Benefit` interface with record implementations
  (free delivery, % discount, early access, exclusive deals, priority support).
  Checkout dispatch lives only in `BenefitService.quoteOrder`.
- **Configurable tier rules** — `TierCriterion` Strategy + `CompositeCriterion`
  (AND/OR) express qualification as data, e.g. Platinum =
  `(orders > 25 AND spend ≥ 10000) OR cohort = PRIME`. `TierEvaluator` is a pure
  resolver. New tiers/perks are edits to `SeedData`, not to services.
- **Subscription lifecycle** — explicit state machine `ACTIVE → {CANCELLED,
  EXPIRED}`; expiry computed lazily against an injected `Clock`.
- **Concurrency** — per-user `KeyedLock` serializes read-modify-write so the
  "one active subscription per user" and atomic-tier-transition invariants hold
  while distinct users run in parallel. `ConcurrentHashMap` stores; a `version`
  token on `Subscription` is the optimistic-locking hook for a future JPA backend.
  `SubscriptionConcurrencyTest` proves it: 50 threads race → exactly one ACTIVE.

## API

| Method | Path | Body |
|---|---|---|
| GET | `/plans`, `/tiers`, `/pricing` | — |
| POST | `/users` | `{id?, name, cohort}` |
| GET | `/users/{id}/eligibility` | — |
| POST | `/users/{id}/orders` | `{value}` (auto-evaluates tier) |
| GET | `/users/{id}/membership` | — |
| GET | `/users/{id}/benefits` | — |
| POST | `/users/{id}/quote` | `{cartValue, category, deliveryFee?}` |
| POST | `/subscriptions` | `{userId, planId, tierId, autoRenew?}` |
| GET | `/subscriptions/{id}` | — |
| POST | `/subscriptions/{id}/upgrade` · `/downgrade` | `{tierId}` |
| POST | `/subscriptions/{id}/cancel` | — |

### curl walkthrough

```bash
curl -s localhost:8080/plans
curl -s -XPOST localhost:8080/users \
     -H 'Content-Type: application/json' \
     -d '{"id":"alice","name":"Alice","cohort":"DEFAULT"}'
curl -s -XPOST localhost:8080/subscriptions \
     -H 'Content-Type: application/json' \
     -d '{"userId":"alice","planId":"plan-monthly","tierId":"tier-silver"}'
# (capture the returned subscription id as SUB)
curl -s -XPOST localhost:8080/subscriptions/$SUB/upgrade \
     -H 'Content-Type: application/json' -d '{"tierId":"tier-gold"}'   # 400 until qualified
for i in $(seq 1 6); do
  curl -s -XPOST localhost:8080/users/alice/orders \
       -H 'Content-Type: application/json' -d '{"value":1200}'
done                                                                    # auto-upgrade to Gold
curl -s localhost:8080/users/alice/membership
```

## Seeded catalogue

Plans: Monthly ₹199 / Quarterly ₹499 / Yearly ₹1499.
Tiers: Silver (all) · Gold (>5 orders OR ≥₹5000/mo) · Platinum
((>25 orders AND ≥₹10000/mo) OR PRIME cohort).
Price = base × tier multiplier (1.0 / 1.5 / 2.0).
