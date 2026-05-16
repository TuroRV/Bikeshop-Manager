package com.jarv.server.dao;

import com.jarv.domain.Customer;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;

public interface CustomerDAO {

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
