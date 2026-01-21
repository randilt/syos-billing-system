package com.syos.infrastructure.repository;

import com.syos.domain.model.User;
import com.syos.domain.repository.UserRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryUserRepository implements UserRepository {
    private final Map<String, User> users = new ConcurrentHashMap<>();

    @Override
    public void save(User user) {
        if (user == null) throw new IllegalArgumentException("User cannot be null");
        users.put(user.getUserId(), user);
    }

    @Override
    public Optional<User> findById(String userId) {
        if (userId == null) throw new IllegalArgumentException("User ID cannot be null");
        return Optional.ofNullable(users.get(userId));
    }

    @Override
    public boolean exists(String userId) {
        if (userId == null) throw new IllegalArgumentException("User ID cannot be null");
        return users.containsKey(userId);
    }
}
