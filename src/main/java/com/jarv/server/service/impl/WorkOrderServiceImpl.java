package com.jarv.server.service.impl;

import com.jarv.domain.*;
import com.jarv.server.dao.WorkOrderDAO;
import com.jarv.server.dao.impl.WorkOrderDAOImpl;
import com.jarv.server.service.WorkOrderService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class WorkOrderServiceImpl implements WorkOrderService {


    private final WorkOrderDAO workOrderDAO = new WorkOrderDAOImpl();

    @Override
    public Optional<WorkOrder> findById(Long id) {
        return workOrderDAO.findById(id);
    }

    @Override
    public List<WorkOrder> findAll() {
        return workOrderDAO.findAll();
    }

    @Override
    public List<WorkOrder> findByCustomer(Customer customer) {
        return workOrderDAO.findByCustomer(customer);
    }

    @Override
    public List<WorkOrder> findByDate(LocalDate date) {
        return workOrderDAO.findByDate(date);
    }

    @Override
    public List<WorkOrder> findByStatus(Status status) {
        return workOrderDAO.findByStatus(status);
    }

    @Override
    public List<WorkOrder> findByBicycle(Bicycle bicycle) {
        return workOrderDAO.findByBicycle(bicycle);
    }

    @Override
    public void insert(WorkOrder workOrder) {
        workOrderDAO.insert(workOrder);
    }

    @Override
    public void update(WorkOrder workOrder) {
        workOrderDAO.update(workOrder);
    }

    @Override
    public void delete(WorkOrder workOrder) {
        workOrderDAO.delete(workOrder);
    }

    @Override
    public void detachBicycle(Bicycle bicycle) {
        workOrderDAO.detachBicycle(bicycle);
    }

    @Override
    public void addLine(WorkOrder workOrder, WorkOrderLine workOrderLine) {
        Optional<WorkOrder> freshWorkOrder = workOrderDAO.findById(workOrder.getId());
        if (freshWorkOrder.isEmpty()) return;
        WorkOrder wo = freshWorkOrder.get();
        workOrderLine.setWorkOrder(wo);
        wo.getLines().add(workOrderLine);
        wo.setEstimatedTime(wo.getEstimatedTime() + workOrderLine.getTime());
        wo.setTotalPrice(wo.getTotalPrice().add(
                workOrderLine.getUnitPrice().multiply(BigDecimal.valueOf(workOrderLine.getQuantity()))));
        workOrderDAO.update(wo);
    }

    @Override
    public void removeLine(WorkOrder workOrder, WorkOrderLine workOrderLine) {
        Optional<WorkOrder> freshWorkOrder = workOrderDAO.findById(workOrder.getId());
        if (freshWorkOrder.isEmpty()) return;
        WorkOrder wo = freshWorkOrder.get();
        wo.getLines().removeIf(l -> l.getId().equals(workOrderLine.getId()));
        wo.setEstimatedTime(wo.getEstimatedTime() - workOrderLine.getTime());
        wo.setTotalPrice(wo.getTotalPrice().subtract(
                workOrderLine.getUnitPrice().multiply(BigDecimal.valueOf(workOrderLine.getQuantity()))));
        workOrderDAO.update(wo);
    }

    @Override
    public void changeStatus(WorkOrder workOrder, Status status) {
        if (!workOrder.getStatus().equals(status)) {
            workOrder.setStatus(status);
            workOrderDAO.update(workOrder);
        }
    }
}
