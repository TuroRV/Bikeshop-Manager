package com.jarv.server.service;

import com.jarv.domain.Bicycle;
import com.jarv.domain.Customer;

import java.util.List;
import java.util.Optional;

public interface BicycleService {

    Optional<Bicycle> findById(Long id);

    List<Bicycle> findAll();

    List<Bicycle> findAllIncludingInactive();

    List<Bicycle> findByCustomer(Customer customer);

    boolean existsBySerialNumber(String serialNumber);

    void insert(Bicycle bicycle);

    void update(Bicycle bicycle);

    boolean delete(Bicycle bicycle);

    boolean forceDelete(Bicycle bicycle);

    void deleteByCustomer(Customer customer);
}
