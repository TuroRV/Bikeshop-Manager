package com.jarv.server.service.impl;

import com.jarv.domain.Customer;
import com.jarv.server.dao.CustomerDAO;
import com.jarv.server.dao.impl.CustomerDAOImpl;
import com.jarv.server.service.CustomerService;

import java.util.List;
import java.util.Optional;

public class CustomerServiceImpl implements CustomerService {

    private final CustomerDAO customerDAO = new CustomerDAOImpl();

    @Override
    public Optional<Customer> findById(Long id) {
        return customerDAO.findById(id);
    }

    @Override
    public List<Customer> findByName(String name) {
        return customerDAO.findByName(name);
    }

    @Override
    public List<Customer> findByEmail(String email) {
        return customerDAO.findByEmail(email);
    }

    @Override
    public List<Customer> findByPhoneNumber(String phoneNumber) {
        return customerDAO.findByPhoneNumber(phoneNumber);
    }

    @Override
    public List<Customer> findAll() {
        return customerDAO.findAll();
    }

    @Override
    public boolean existsByPhoneNumber(String phoneNumber, Long excludeId) {
        return customerDAO.existsByPhoneNumber(phoneNumber, excludeId);
    }

    @Override
    public boolean existsByEmail(String email, Long excludeId) {
        return customerDAO.existsByEmail(email, excludeId);
    }

    @Override
    public void insert(Customer customer) {
        customerDAO.insert(customer);
    }

    @Override
    public void update(Customer customer) {
        customerDAO.update(customer);
    }

    @Override
    public void delete(Customer customer) {
        customerDAO.delete(customer);
    }
}
