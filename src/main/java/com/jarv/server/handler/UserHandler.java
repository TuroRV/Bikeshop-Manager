package com.jarv.server.handler;

import com.jarv.domain.User;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import com.jarv.server.service.UserService;
import com.jarv.server.service.impl.UserServiceImpl;

import java.util.List;
import java.util.Optional;

public class UserHandler implements Handler {

    private final UserService userService = new UserServiceImpl();

    @Override
    public Response handle(Request request) {
        Response response = null;

        switch (request.getOperation()) {
            case GET_USER_BY_ID:
                Long id = (Long) request.getData();
                Optional<User> user = userService.findById(id);
                if (user.isPresent()) {
                    response = new Response(true, user.get(), null);
                } else {
                    response = new Response(false, null, "Usuario no encontrado");
                }
                break;
            case GET_ALL_USERS:
                List<User> users = userService.findAll();
                response = new Response(true, users, null);
                break;
            case GET_USER_BY_USERNAME:
                String username = (String) request.getData();
                Optional<User> userByUsername = userService.findByUsername(username);
                if (userByUsername.isPresent()) {
                    response = new Response(true, userByUsername.get(), null);
                } else {
                    response = new Response(false, null, "Usuario no encontrado");
                }
                break;
            case INSERT_USER:
                User newUser = (User) request.getData();
                userService.insert(newUser);
                response = new Response(true, null, null);
                break;
            case UPDATE_USER:
                User updatedUser = (User) request.getData();
                userService.update(updatedUser);
                response = new Response(true, null, null);
                break;
            case DELETE_USER:
                User deletedUser = (User) request.getData();
                userService.delete(deletedUser);
                response = new Response(true, null, null);
                break;
            case LOGIN_USER:
                String[] credentials = (String[]) request.getData();
                boolean validated = userService.validateLogin(credentials[0], credentials[1]);
                if (validated) {
                    Optional<User> loggedUser = userService.findByUsername(credentials[0]);
                    response = new Response(true, loggedUser.get(), null);
                } else {
                    response = new Response(false, null, "Credenciales incorrectas");
                }
                break;
        }
        return response;
    }
}
