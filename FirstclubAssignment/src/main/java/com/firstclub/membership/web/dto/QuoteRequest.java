package com.firstclub.membership.web.dto;

import java.math.BigDecimal;

/** Body for POST /users/{id}/quote. {@code deliveryFee} defaults to 49 when null. */
public record QuoteRequest(BigDecimal cartValue, String category, BigDecimal deliveryFee) {}
