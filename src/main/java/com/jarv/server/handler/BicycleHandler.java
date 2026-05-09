package com.jarv.server.handler;

import com.jarv.domain.Bicycle;
import com.jarv.domain.Customer;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import com.jarv.server.service.BicycleService;
import com.jarv.server.service.WorkOrderService;
import com.jarv.server.service.impl.BicycleServiceImpl;
import com.jarv.server.service.impl.WorkOrderServiceImpl;

import java.util.List;
import java.util.Optional;

public class BicycleHandler implements Handler {

    private final BicycleService bicycleService = new BicycleServiceImpl();
    private final WorkOrderService workOrderService = new WorkOrderServiceImpl();

    @Override
    public Response handle(Request request) {
        Response response = null;

        switch (request.getOperation()) {
            case GET_BICYCLE_BY_ID:
                Long id = (Long) request.getData();
                Optional<Bicycle> bicycle = bicycleService.findById(id);
                if (bicycle.isPresent()) {
                    response = new Response(true, bicycle.get(), null);
                } else {
                    response = new Response(false, null, "Bicicleta no encontrada");
                }
                break;
            case GET_ALL_BICYCLES:
                List<Bicycle> bicycles = bicycleService.findAll();
                response = new Response(true, bicycles, null);
                break;
            case GET_ALL_BICYCLES_INCLUDING_INACTIVE:
                List<Bicycle> allBicycles = bicycleService.findAllIncludingInactive();
                response = new Response(true, allBicycles, null);
                break;
            case REACTIVATE_BICYCLE:
                Bicycle bicycleToReactivate = (Bicycle) request.getData();
                bicycleToReactivate.setActive(true);
                bicycleService.update(bicycleToReactivate);
                response = new Response(true, null, null);
                break;
            case GET_BICYCLES_BY_CUSTOMER:
                Customer customer = (Customer) request.getData();
                List<Bicycle> customerBicycles = bicycleService.findByCustomer(customer);
                response = new Response(true, customerBicycles, null);
                break;
            case INSERT_BICYCLE:
                Bicycle newBicycle = (Bicycle) request.getData();
                if (bicycleService.existsBySerialNumber(newBicycle.getSerialNumber())) {
                    response = new Response(false, null, "Ya existe una bicicleta con ese número de serie");
                } else {
                    bicycleService.insert(newBicycle);
                    response = new Response(true, null, null);
                }
                break;
            case UPDATE_BICYCLE:
                Bicycle updatedBicycle = (Bicycle) request.getData();
                bicycleService.update(updatedBicycle);
                response = new Response(true, null, null);
                break;
            case DELETE_BICYCLE:
                Bicycle deletedBicycle = (Bicycle) request.getData();
                boolean deleted = bicycleService.delete(deletedBicycle);
                response = new Response(deleted, null, deleted ? null : "No se pudo eliminar la bicicleta");
                break;
            case FORCE_DELETE_BICYCLE:
                Bicycle forceDeleteBicycle = (Bicycle) request.getData();
                workOrderService.detachBicycle(forceDeleteBicycle);
                boolean forceDeleted = bicycleService.forceDelete(forceDeleteBicycle);
                response = new Response(forceDeleted, null, forceDeleted ? null : "No se pudo eliminar la bicicleta");
                break;
        }
        return response;
    }
}
