package com.jarv.server.handler;

import com.jarv.domain.WorkOrder;
import com.jarv.domain.WorkOrderLine;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import com.jarv.server.service.WorkOrderLineService;
import com.jarv.server.service.impl.WorkOrderLineServiceImpl;
import jakarta.persistence.OptimisticLockException;

import java.util.List;
import java.util.Optional;

public class WorkOrderLineHandler implements Handler {

    private final WorkOrderLineService workOrderLineService = new WorkOrderLineServiceImpl();

    @Override
    public Response handle(Request request) {

        Response response = null;

        switch (request.getOperation()) {
            case GET_WORKORDERLINE_BY_ID:
                Long id = (Long) request.getData();
                Optional<WorkOrderLine> workOrderLine = workOrderLineService.findById(id);
                if (workOrderLine.isPresent()) {
                    response = new Response(true, workOrderLine.get(), null);
                } else {
                    response = new Response(false, null, "Línea de trabajo no encontrada");
                }
                break;
            case GET_WORKORDERLINES_BY_WORKORDER:
                WorkOrder workOrder = (WorkOrder) request.getData();
                List<WorkOrderLine> workOrderLines = workOrderLineService.findByWorkOrder(workOrder);
                response = new Response(true, workOrderLines, null);
                break;
            case INSERT_WORKORDERLINE:
                WorkOrderLine newWorkOrderLine = (WorkOrderLine) request.getData();
                try {
                    workOrderLineService.insert(newWorkOrderLine);
                    response = new Response(true, null, null);
                } catch (Exception e) {
                    response = new Response(false, null, "Error al insertar: es posible que el encargo haya sido eliminado.");
                }
                break;
            case UPDATE_WORKORDERLINE:
                WorkOrderLine updatedWorkOrderLine = (WorkOrderLine) request.getData();
                try {
                    workOrderLineService.update(updatedWorkOrderLine);
                    response = new Response(true, null, null);
                } catch (OptimisticLockException e) {
                    response = new Response(false, null, "El encargo ha sido modificado por otro usuario. Por favor, recarga los datos");
                } catch (IllegalStateException e) {
                    response = new Response(false, null, e.getMessage());
                } catch (Exception e) {
                    response = new Response(false, null, "Error al actualizar: es posible que el encargo haya sido eliminado.");
                }
                break;
            case DELETE_WORKORDERLINE:
                WorkOrderLine deletedWorkOrderLine = (WorkOrderLine) request.getData();
                try {
                    workOrderLineService.delete(deletedWorkOrderLine);
                    response = new Response(true, null, null);
                } catch (OptimisticLockException e) {
                    response = new Response(false, null, "El encargo ha sido modificado por otro usuario. Por favor, recarga los datos");
                } catch (IllegalStateException e) {
                    response = new Response(false, null, e.getMessage());
                } catch (Exception e) {
                    response = new Response(false, null, "Error al eliminar: es posible que el encargo ya haya sido eliminado.");
                }
                break;
        }

        return response;
    }
}
