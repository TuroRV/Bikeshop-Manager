package com.jarv.server.service;

import com.jarv.domain.Customer;
import com.jarv.domain.Status;
import com.jarv.domain.WorkOrder;
import com.jarv.domain.WorkOrderLine;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WorkOrderService {
    Optional<WorkOrder> findById(Long id);

    List<WorkOrder> findAll();

    List<WorkOrder> findByCustomer(Customer customer);

    List<WorkOrder> findByDate(LocalDate date);

    List<WorkOrder> findByStatus(Status status);

    void insert(WorkOrder workOrder);

    void update(WorkOrder workOrder);

    void delete(WorkOrder workOrder);

    void addLine(WorkOrder workOrder, WorkOrderLine workOrderLine);

    void removeLine(WorkOrder workOrder, WorkOrderLine workOrderLine);

    void changeStatus(WorkOrder workOrder, Status status);

}
