package com.jarv.server.service.impl;

import com.jarv.domain.WorkOrder;
import com.jarv.domain.WorkOrderLine;
import com.jarv.server.dao.WorkOrderLineDAO;
import com.jarv.server.dao.impl.WorkOrderLineDAOImpl;
import com.jarv.server.service.WorkOrderLineService;

import java.util.List;
import java.util.Optional;

public class WorkOrderLineServiceImpl implements WorkOrderLineService {

    private final WorkOrderLineDAO workOrderLineDAO = new WorkOrderLineDAOImpl();

    @Override
    public Optional<WorkOrderLine> findById(Long id) {
        return workOrderLineDAO.findById(id);
    }

    @Override
    public List<WorkOrderLine> findByWorkOrder(WorkOrder workOrder) {
        return workOrderLineDAO.findByWorkOrder(workOrder);
    }

    @Override
    public void insert(WorkOrderLine workOrderLine) {
        workOrderLineDAO.insert(workOrderLine);
    }

    @Override
    public void update(WorkOrderLine workOrderLine) {
        workOrderLineDAO.update(workOrderLine);
    }

    @Override
    public void delete(WorkOrderLine workOrderLine) {
        workOrderLineDAO.delete(workOrderLine);
    }
}
