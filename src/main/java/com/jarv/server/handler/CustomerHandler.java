package com.jarv.server.handler;

import com.jarv.domain.Customer;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import com.jarv.server.service.BicycleService;
import com.jarv.server.service.CustomerService;
import com.jarv.server.service.WorkOrderService;
import com.jarv.server.service.impl.BicycleServiceImpl;
import com.jarv.server.service.impl.CustomerServiceImpl;
import com.jarv.server.service.impl.WorkOrderServiceImpl;

import java.util.List;
import java.util.Optional;

public class CustomerHandler implements Handler {

    private final CustomerService customerService = new CustomerServiceImpl();
    private final BicycleService bicycleService = new BicycleServiceImpl();
    private final WorkOrderService workOrderService = new WorkOrderServiceImpl();

    @Override
    public Response handle(Request request) {
        Response response = null;

        switch (request.getOperation()) {
            case GET_CUSTOMER_BY_ID:
                Long id = (Long) request.getData();
                Optional<Customer> customer = customerService.findById(id);
                if (customer.isPresent()) {
                    response = new Response(true, customer.get(), null);
                } else {
                    response = new Response(false, null, "Cliente no encontrado");
                }
                break;
            case GET_CUSTOMER_BY_NAME:
                String name = (String) request.getData();
                List<Customer> customersByName = customerService.findByName(name);
                response = new Response(true, customersByName, null);
                break;
            case GET_CUSTOMER_BY_EMAIL:
                String email = (String) request.getData();
                List<Customer> customersByEmail = customerService.findByEmail(email);
                response = new Response(true, customersByEmail, null);
                break;
            case GET_CUSTOMER_BY_PHONE:
                String phoneNumber = (String) request.getData();
                List<Customer> customersByPhoneNumber = customerService.findByPhoneNumber(phoneNumber);
                response = new Response(true, customersByPhoneNumber, null);
                break;
            case GET_ALL_CUSTOMERS:
                List<Customer> customers = customerService.findAll();
                response = new Response(true, customers, null);
                break;
            case INSERT_CUSTOMER:
                Customer newCustomer = (Customer) request.getData();
                if (customerService.existsByEmail(newCustomer.getEmail(), null)) {
                    response = new Response(false, null, "Ya existe un cliente con este email.");
                } else if (customerService.existsByPhoneNumber(newCustomer.getPhoneNumber(), null)) {
                    response = new Response(false, null, "Ya existe un cliente con este número de teléfono.");
                } else {
                    customerService.insert(newCustomer);
                    response = new Response(true, null, null);
                }
                break;
            case UPDATE_CUSTOMER:
                Customer updatedCustomer = (Customer) request.getData();
                if (customerService.existsByEmail(updatedCustomer.getEmail(), updatedCustomer.getId())) {
                    response = new Response(false, null, "Ya existe un cliente con este email.");
                } else if (customerService.existsByPhoneNumber(updatedCustomer.getPhoneNumber(), updatedCustomer.getId())) {
                    response = new Response(false, null, "Ya existe un cliente con este número de teléfono.");
                } else {
                    customerService.update(updatedCustomer);
                    response = new Response(true, null, null);
                }
                break;
            case DELETE_CUSTOMER:
                Customer deletedCustomer = (Customer) request.getData();
                workOrderService.detachBicyclesByCustomer(deletedCustomer);
                workOrderService.deleteByCustomer(deletedCustomer);
                bicycleService.deleteByCustomer(deletedCustomer);
                customerService.delete(deletedCustomer);
                response = new Response(true, null, null);
                break;
        }
        return response;
    }
}
