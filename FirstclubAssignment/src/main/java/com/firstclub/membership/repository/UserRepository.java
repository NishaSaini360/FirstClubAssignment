package com.firstclub.membership.repository;
import org.springframework.stereotype.Repository;

import com.firstclub.membership.domain.User;

/** Repository for {@link User} aggregates. */
@Repository
public final class UserRepository extends InMemoryRepository<User> {
    @Override
    protected String idOf(User user) {
        return user.id();
    }
}
