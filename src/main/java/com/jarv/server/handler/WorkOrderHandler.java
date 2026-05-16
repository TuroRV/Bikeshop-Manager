package com.jarv.server.handler;

import com.jarv.domain.*;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import com.jarv.server.service.WorkOrderService;
import com.jarv.server.service.impl.WorkOrderServiceImpl;
import jakarta.persistence.OptimisticLockException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class WorkOrderHandler implements Handler {
    private final WorkOrderService workOrderService = new WorkOrderServiceImpl();

    @Override
    public Response handle(Request request) {
        Response response = null;
        switch (request.getOperation()) {
            case GET_WORKORDER_BY_ID:
                Long id = (Long) request.getData();
                Optional<WorkOrder> workOrder = workOrderService.findById(id);
                if (workOrder.isPresent()) {
                    response = new Response(true, workOrder.get(), null);
                } else {
                    response = new Response(false, null, "Orden de trabajo no encontrada");
                }
                break;
            case GET_ALL_WORKORDERS:
                List<WorkOrder> workOrders = workOrderService.findAll();
                response = new Response(true, workOrders, null);
                break;
            case GET_WORKORDERS_BY_CUSTOMER:
                Customer customer = (Customer) request.getData();
                List<WorkOrder> customerWorkOrders = workOrderService.findByCustomer(customer);
                response = new Response(true, customerWorkOrders, null);
                break;
            case GET_WORKORDERS_BY_DATE:
                LocalDate date = (LocalDate) request.getData();
                List<WorkOrder> dateWorkOrders = workOrderService.findByDate(date);
                response = new Response(true, dateWorkOrders, null);
                break;
            case GET_WORKORDERS_BY_STATUS:
                Status status = (Status) request.getData();
                List<WorkOrder> statusWorkOrders = workOrderService.findByStatus(status);
                response = new Response(true, statusWorkOrders, null);
                break;
            case INSERT_WORKORDER:
                WorkOrder newWorkOrder = (WorkOrder) request.getData();
                workOrderService.insert(newWorkOrder);
                response = new Response(true, newWorkOrder, null);
                break;
            case UPDATE_WORKORDER:
                WorkOrder updatedWorkOrder = (WorkOrder) request.getData();
                try {
                    if (workOrderService.findById(updatedWorkOrder.getId()).isEmpty()) {
                        response = new Response(false, null, "El encargo ya no existe. Regrese al calendario");
                    } else {
                        workOrderService.update(updatedWorkOrder);
                        response = new Response(true, null, null);
                    }
                } catch (OptimisticLockException e) {
                    response = new Response(false, null, "El encargo ha sido modificado por otro usuario. Por favor, recarga los datos");
                }
                break;
            case DELETE_WORKORDER:
                WorkOrder deletedWorkOrder = (WorkOrder) request.getData();
                try {
                    workOrderService.delete(deletedWorkOrder);
                    response = new Response(true, null, null);
                } catch (IllegalStateException e) {
                    response = new Response(false, null, e.getMessage());
                } catch (Exception e) {
                    e.printStackTrace();
                    response = new Response(false, null, "Error interno al intentar borrar el encargo.");
                }
                break;
            case ADD_LINE:
                Object[] data = (Object[]) request.getData();
                WorkOrder workOrderToAddLine = (WorkOrder) data[0];
                WorkOrderLine workOrderLineToAdd = (WorkOrderLine) data[1];
                try {
                    if (workOrderService.findById(workOrderToAddLine.getId()).isEmpty()) {
                        response = new Response(false, null, "El encargo ya no existe. Regrese al calendario");
                    } else {
                        workOrderService.addLine(workOrderToAddLine, workOrderLineToAdd);
                        response = new Response(true, null, null);
                    }
                } catch (OptimisticLockException e) {
                    response = new Response(false, null, "El encargo ha sido modificado por otro usuario. Por favor, recarga los datos");
                } catch (IllegalStateException e) {
                    response = new Response(false, null, e.getMessage());
                } catch (Exception e) {
                    response = new Response(false, null, "Error interno inesperado al procesar la petición.");
                }
                break;
            case REMOVE_LINE:
                Object[] data2 = (Object[]) request.getData();
                WorkOrder workOrderToRemoveLine = (WorkOrder) data2[0];
                WorkOrderLine workOrderLineToRemove = (WorkOrderLine) data2[1];
                try {
                    if (workOrderService.findById(workOrderToRemoveLine.getId()).isEmpty()) {
                        response = new Response(false, null, "El encargo ya no existe. Regrese al calendario");
                    } else {
                        workOrderService.removeLine(workOrderToRemoveLine, workOrderLineToRemove);
                        response = new Response(true, null, null);
                    }
                } catch (OptimisticLockException e) {
                    response = new Response(false, null, "El encargo ha sido modificado por otro usuario. Por favor, recarga los datos");
                } catch (IllegalStateException e) {
                    response = new Response(false, null, "Error al eliminar la pieza/prestación, es posible que el encargo ya esté terminado. Pulsa actualizar.");
                } catch (Exception e) {
                    response = new Response(false, null, "Error interno inesperado al procesar la petición.");
                }
                break;
            case CHANGE_STATUS:
                Object[] data3 = (Object[]) request.getData();
                WorkOrder workOrderToChangeStatus = (WorkOrder) data3[0];
                Status newStatus = (Status) data3[1];
                try {
                    if (workOrderService.findById(workOrderToChangeStatus.getId()).isEmpty()) {
                        response = new Response(false, null, "El encargo ya no existe. Regrese al calendario");
                    } else {
                        workOrderService.changeStatus(workOrderToChangeStatus, newStatus);
                        response = new Response(true, null, null);
                    }
                } catch (OptimisticLockException e) {
                    response = new Response(false, null, "El encargo ha sido modificado por otro usuario. Por favor, recarga los datos");
                } catch (IllegalStateException e) {
                    response = new Response(false, null, e.getMessage());
                } catch (Exception e) {
                    response = new Response(false, null, "Error interno inesperado al procesar la petición.");
                }
                break;
            case GET_WORKORDERS_BY_BICYCLE:
                Bicycle bicycle = (Bicycle) request.getData();
                List<WorkOrder> bicycleWorkOrders = workOrderService.findByBicycle(bicycle);
                response = new Response(true, bicycleWorkOrders, null);
                break;

        }
        return response;
    }
}
