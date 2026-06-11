package com.firstclub.membership.domain.benefit;

import java.util.Map;

/**
 * A perk attached to a membership tier.
 *
 * <p>This is the key extensibility seam of the system: tiers hold a list of
 * {@code Benefit}s, and new perks can be introduced by adding an implementation
 * without touching tier, subscription, or pricing code. Behaviour that depends
 * on the concrete kind of benefit (e.g. computing a discount) is resolved by the
 * caller via {@link #type()} + a downcast, or by adding behaviour to the interface.
 */
public interface Benefit {

    /** Discriminator used for serialization and capability lookups. */
    BenefitType type();

    /** Human-readable, customer-facing description. */
    String describe();

    /** Flat representation for JSON responses. */
    Map<String, Object> toMap();
}
