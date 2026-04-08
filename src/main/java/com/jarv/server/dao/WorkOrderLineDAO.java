package com.jarv.server.dao;

import com.jarv.domain.WorkOrder;
import com.jarv.domain.WorkOrderLine;

import java.util.List;
import java.util.Optional;

public interface WorkOrderLineDAO {
    Optional<WorkOrderLine> findById(Long id);

    List<WorkOrderLine> findByWorkOrder(WorkOrder workOrder);

    void insert(WorkOrderLine workOrderLine);

    void update(WorkOrderLine workOrderLine);

    void delete(WorkOrderLine workOrderLine);
}
