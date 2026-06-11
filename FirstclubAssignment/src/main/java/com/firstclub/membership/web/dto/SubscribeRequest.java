package com.firstclub.membership.web.dto;

/** Body for POST /subscriptions. {@code autoRenew} defaults to true when null. */
public record SubscribeRequest(String userId, String planId, String tierId, Boolean autoRenew) {}
