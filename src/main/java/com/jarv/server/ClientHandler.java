package com.jarv.server;

import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import com.jarv.server.handler.*;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final BicycleHandler bicycleHandler = new BicycleHandler();
    private final CustomerHandler customerHandler = new CustomerHandler();
    private final LaborHandler laborHandler = new LaborHandler();
    private final PieceHandler pieceHandler = new PieceHandler();
    private final UserHandler userHandler = new UserHandler();
    private final WorkOrderHandler workOrderHandler = new WorkOrderHandler();
    private final WorkOrderLineHandler workOrderLineHandler = new WorkOrderLineHandler();


    private final Socket socket;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {

        try (ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

            while (true) {
                Request request = (Request) in.readObject();
                if (request == null) {
                    break;
                }
                Response response = procressRequest(request);
                out.writeObject(response);
                out.flush();
            }

        } catch (IOException e) {
            System.out.println("Cliente desconectado: " + socket.getInetAddress());
        } catch (ClassNotFoundException e) {
            System.out.println("Error deserializando el objeto: " + e.getMessage());
        }

    }

    private Response procressRequest(Request request) {

        Response response = null;

        switch (request.getOperation()) {
            // Bicycle cases
            case GET_BICYCLE_BY_ID:
            case GET_ALL_BICYCLES:
            case GET_ALL_BICYCLES_INCLUDING_INACTIVE:
            case REACTIVATE_BICYCLE:
            case GET_BICYCLES_BY_CUSTOMER:
            case INSERT_BICYCLE:
            case UPDATE_BICYCLE:
            case DELETE_BICYCLE:
            case FORCE_DELETE_BICYCLE:
                response = bicycleHandler.handle(request);
                break;
            // Customer cases
            case GET_CUSTOMER_BY_ID:
            case GET_CUSTOMER_BY_NAME:
            case GET_CUSTOMER_BY_EMAIL:
            case GET_CUSTOMER_BY_PHONE:
            case GET_ALL_CUSTOMERS:
            case INSERT_CUSTOMER:
            case UPDATE_CUSTOMER:
            case DELETE_CUSTOMER:
                response = customerHandler.handle(request);
                break;
            // Labor cases
            case GET_LABOR_BY_ID:
            case GET_LABOR_BY_NAME:
            case GET_ALL_LABORS:
            case INSERT_LABOR:
            case UPDATE_LABOR:
            case DELETE_LABOR:
                response = laborHandler.handle(request);
                break;
            // User cases
            case GET_USER_BY_ID:
            case GET_ALL_USERS:
            case GET_USER_BY_USERNAME:
            case INSERT_USER:
            case UPDATE_USER:
            case DELETE_USER:
            case LOGIN_USER:
            case CHANGE_PASSWORD:
                response = userHandler.handle(request);
                break;
            // Piece cases
            case GET_PIECE_BY_ID:
            case GET_PIECE_BY_NAME:
            case GET_ALL_PIECES:
            case INSERT_PIECE:
            case UPDATE_PIECE:
            case DELETE_PIECE:
                response = pieceHandler.handle(request);
                break;
            // WorkOrderCases
            case GET_WORKORDERS_BY_BICYCLE:
            case GET_WORKORDER_BY_ID:
            case GET_ALL_WORKORDERS:
            case GET_WORKORDERS_BY_CUSTOMER:
            case GET_WORKORDERS_BY_DATE:
            case GET_WORKORDERS_BY_STATUS:
            case INSERT_WORKORDER:
            case UPDATE_WORKORDER:
            case DELETE_WORKORDER:
            case ADD_LINE:
            case REMOVE_LINE:
            case CHANGE_STATUS:
                response = workOrderHandler.handle(request);
                break;
            // WorkOrderLine cases
            case GET_WORKORDERLINE_BY_ID:
            case GET_WORKORDERLINES_BY_WORKORDER:
            case INSERT_WORKORDERLINE:
            case UPDATE_WORKORDERLINE:
            case DELETE_WORKORDERLINE:
                response = workOrderLineHandler.handle(request);
                break;
        }

        return response;
    }
}