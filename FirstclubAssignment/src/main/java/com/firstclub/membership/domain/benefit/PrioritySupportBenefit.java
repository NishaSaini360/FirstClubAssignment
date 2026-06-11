package com.firstclub.membership.domain.benefit;

import java.util.Map;

/** Priority customer support with a target first-response SLA. */
public record PrioritySupportBenefit(int responseSlaMinutes) implements Benefit {

    public PrioritySupportBenefit {
        if (responseSlaMinutes <= 0) {
            throw new IllegalArgumentException("responseSlaMinutes must be > 0");
        }
    }

    @Override
    public BenefitType type() {
        return BenefitType.PRIORITY_SUPPORT;
    }

    @Override
    public String describe() {
        return "Priority support (~" + responseSlaMinutes + " min response)";
    }

    @Override
    public Map<String, Object> toMap() {
        return Map.of(
                "type", type().name(),
                "responseSlaMinutes", responseSlaMinutes,
                "description", describe());
    }
}
