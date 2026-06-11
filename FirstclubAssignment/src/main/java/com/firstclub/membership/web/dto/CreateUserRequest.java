package com.firstclub.membership.web.dto;

/** Body for POST /users. {@code id} is optional (auto-generated when blank). */
public record CreateUserRequest(String id, String name, String cohort) {}
