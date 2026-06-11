package com.firstclub.membership.domain;

import java.time.Instant;
import java.time.Period;
import java.time.ZoneOffset;

/**
 * Supported billing durations. Each cycle knows how to advance an instant to the
 * next renewal date, so expiry logic lives in one place.
 */
public enum BillingCycle {
    MONTHLY(Period.ofMonths(1)),
    QUARTERLY(Period.ofMonths(3)),
    YEARLY(Period.ofYears(1));

    private final Period period;

    BillingCycle(Period period) {
        this.period = period;
    }

    public Period period() {
        return period;
    }

    /** Expiry instant if a subscription on this cycle starts at {@code start}. */
    public Instant expiryFrom(Instant start) {
        return start.atZone(ZoneOffset.UTC).plus(period).toInstant();
    }
}
