package com.jarv.server.dao;

import com.jarv.domain.Bicycle;
import com.jarv.domain.Customer;
import com.jarv.domain.Status;
import com.jarv.domain.WorkOrder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WorkOrderDAO {
    Optional<WorkOrder> findById(Long id);

    List<WorkOrder> findAll();

    List<WorkOrder> findByCustomer(Customer customer);

    List<WorkOrder> findByBicycle(Bicycle bicycle);

    List<WorkOrder> findByStatus(Status status);

    List<WorkOrder> findByDate(LocalDate date);

    void insert(WorkOrder workOrder);

    void update(WorkOrder workOrder);

    void delete(WorkOrder workOrder);

    void detachBicycle(Bicycle bicycle);

    void detachBicyclesByCustomer(Customer customer);

    void deleteByCustomer(Customer customer);
}
