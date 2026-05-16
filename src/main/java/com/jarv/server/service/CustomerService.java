package com.jarv.server.service;

import com.jarv.domain.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerService {

    Optional<Customer> findById(Long id);

    List<Customer> findByName(String name);

    List<Customer> findByEmail(String email);

    List<Customer> findByPhoneNumber(String phoneNumber);

    List<Customer> findAll();

    boolean existsByPhoneNumber(String phoneNumber, Long excludeId);

    boolean existsByEmail(String email, Long excludeId);

    void insert(Customer customer);

    void update(Customer customer);

    void delete(Customer customer);
}
