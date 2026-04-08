package com.jarv.server.dao;

import com.jarv.domain.User;

import java.util.List;
import java.util.Optional;

public interface UserDAO {
    Optional<User> findById(Long id);

    List<User> findAll();

    Optional<User> findByUsername(String username);

    void insert(User user);

    void update(User user);

    void delete(User user);
}
