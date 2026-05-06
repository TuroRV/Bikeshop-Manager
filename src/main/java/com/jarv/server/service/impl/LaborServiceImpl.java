package com.jarv.server.service.impl;

import com.jarv.domain.Labor;
import com.jarv.server.dao.LaborDAO;
import com.jarv.server.dao.impl.LaborDAOImpl;
import com.jarv.server.service.LaborService;

import java.util.List;
import java.util.Optional;

public class LaborServiceImpl implements LaborService {

    private final LaborDAO laborDAO = new LaborDAOImpl();

    @Override
    public Optional<Labor> findById(Long id) {
        return laborDAO.findById(id);
    }

    @Override
    public List<Labor> findByName(String name) {
        return laborDAO.findByName(name);
    }

    @Override
    public List<Labor> findAll() {
        return laborDAO.findAll();
    }

    @Override
    public void insert(Labor labor) {
        laborDAO.insert(labor);
    }

    @Override
    public void update(Labor labor) {
        laborDAO.update(labor);
    }

    @Override
    public void delete(Labor labor) {
        laborDAO.delete(labor);
    }
}
