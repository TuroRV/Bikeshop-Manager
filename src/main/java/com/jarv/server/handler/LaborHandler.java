package com.jarv.server.handler;

import com.jarv.domain.Labor;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import com.jarv.server.service.LaborService;
import com.jarv.server.service.impl.LaborServiceImpl;

import java.util.List;
import java.util.Optional;

public class LaborHandler implements Handler {

    private final LaborService laborService = new LaborServiceImpl();

    @Override
    public Response handle(Request request) {
        Response response = null;
        switch (request.getOperation()) {
            case GET_LABOR_BY_ID:
                Long id = (Long) request.getData();
                Optional<Labor> labor = laborService.findById(id);
                if (labor.isPresent()) {
                    response = new Response(true, labor.get(), null);
                } else {
                    response = new Response(false, null, "Mano de obra no encontrada");
                }
                break;
            case GET_LABOR_BY_NAME:
                String name = (String) request.getData();
                List<Labor> laborsByName = laborService.findByName(name);
                response = new Response(true, laborsByName, null);
                break;
            case GET_ALL_LABORS:
                List<Labor> labors = laborService.findAll();
                response = new Response(true, labors, null);
                break;
            case INSERT_LABOR:
                Labor newLabor = (Labor) request.getData();
                laborService.insert(newLabor);
                response = new Response(true, null, null);
                break;
            case UPDATE_LABOR:
                Labor updatedLabor = (Labor) request.getData();
                laborService.update(updatedLabor);
                response = new Response(true, null, null);
                break;
            case DELETE_LABOR:
                Labor deletedLabor = (Labor) request.getData();
                laborService.delete(deletedLabor);
                response = new Response(true, null, null);
                break;
        }
        return response;
    }
}
