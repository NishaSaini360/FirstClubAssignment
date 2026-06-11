package com.firstclub.membership.web.dto;

import java.math.BigDecimal;

/** Body for POST /users/{id}/orders. */
public record PlaceOrderRequest(BigDecimal value) {}
