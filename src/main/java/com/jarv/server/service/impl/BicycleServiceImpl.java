package com.jarv.server.service.impl;

import com.jarv.domain.Bicycle;
import com.jarv.domain.Customer;
import com.jarv.server.dao.BicycleDAO;
import com.jarv.server.dao.impl.BicycleDAOImpl;
import com.jarv.server.service.BicycleService;

import java.util.List;
import java.util.Optional;

public class BicycleServiceImpl implements BicycleService {

    private final BicycleDAO bicycleDAO = new BicycleDAOImpl();

    @Override
    public Optional<Bicycle> findById(Long id) {
        return bicycleDAO.findById(id);
    }

    @Override
    public List<Bicycle> findAll() {
        return bicycleDAO.findAll();
    }

    @Override
    public List<Bicycle> findAllIncludingInactive() {
        return bicycleDAO.findAllIncludingInactive();
    }

    @Override
    public List<Bicycle> findByCustomer(Customer customer) {
        return bicycleDAO.findByCustomer(customer);
    }

    @Override
    public boolean existsBySerialNumber(String serialNumber) {
        return bicycleDAO.existsBySerialNumber(serialNumber);
    }

    @Override
    public void insert(Bicycle bicycle) {
        bicycleDAO.insert(bicycle);
    }

    @Override
    public void update(Bicycle bicycle) {
        bicycleDAO.update(bicycle);
    }

    @Override
    public boolean delete(Bicycle bicycle) {
        return bicycleDAO.delete(bicycle);
    }

    @Override
    public boolean forceDelete(Bicycle bicycle) {
        return bicycleDAO.forceDelete(bicycle);
    }

    @Override
    public void deleteByCustomer(Customer customer) {
        bicycleDAO.deleteByCustomer(customer);
    }
}
