package com.jarv.server.service;

import com.jarv.domain.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    Optional<User> findById(Long id);

    List<User> findAll();

    Optional<User> findByUsername(String username);

    boolean validateLogin(String username, String password);

    void insert(User user);

    void update(User user);

    void delete(User user);
}
