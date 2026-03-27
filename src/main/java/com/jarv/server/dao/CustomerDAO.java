package com.jarv.server.dao;

import com.jarv.domain.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerDAO {

    Optional<Customer> findById(Long id);

    List<Customer> findAll();

    void insert(Customer customer);

    void update(Customer customer);

    void delete(Customer customer);
}
