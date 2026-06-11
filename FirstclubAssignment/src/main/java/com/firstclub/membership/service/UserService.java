package com.firstclub.membership.service;
import org.springframework.stereotype.Service;

import com.firstclub.membership.domain.User;
import com.firstclub.membership.repository.UserRepository;

import java.util.UUID;

/** Thin service for user registration and lookup. */
@Service
public final class UserService {

    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    public User create(String id, String name, String cohort) {
        String userId = (id == null || id.isBlank()) ? "usr-" + UUID.randomUUID().toString().substring(0, 8) : id;
        if (users.findById(userId).isPresent()) {
            throw DomainException.conflict("user '" + userId + "' already exists");
        }
        return users.save(new User(userId, name, cohort));
    }

    public User require(String userId) {
        return users.findById(userId).orElseThrow(() -> DomainException.notFound("user '" + userId + "'"));
    }
}
