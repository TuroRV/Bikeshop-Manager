package com.jarv.server.service;

import com.jarv.domain.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WorkOrderService {
    Optional<WorkOrder> findById(Long id);

    List<WorkOrder> findAll();

    List<WorkOrder> findByCustomer(Customer customer);

    List<WorkOrder> findByDate(LocalDate date);

    List<WorkOrder> findByStatus(Status status);

    List<WorkOrder> findByBicycle(Bicycle bicycle);

    void insert(WorkOrder workOrder);

    void update(WorkOrder workOrder);

    void delete(WorkOrder workOrder);

    void detachBicycle(Bicycle bicycle);

    void addLine(WorkOrder workOrder, WorkOrderLine workOrderLine);

    void removeLine(WorkOrder workOrder, WorkOrderLine workOrderLine);

    void changeStatus(WorkOrder workOrder, Status status);


    void detachBicyclesByCustomer(Customer deletedCustomer);

    void deleteByCustomer(Customer deletedCustomer);
}
