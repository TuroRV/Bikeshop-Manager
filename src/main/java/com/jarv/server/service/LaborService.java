package com.jarv.server.service;

import com.jarv.domain.Labor;

import java.util.List;
import java.util.Optional;

public interface LaborService {
    Optional<Labor> findById(Long id);

    List<Labor> findByName(String name);

    List<Labor> findAll();

    void insert(Labor labor);

    void update(Labor labor);

    void delete(Labor labor);
}
