package com.jarv.server;

import com.jarv.server.service.impl.UserServiceImpl;
import com.jarv.domain.Role;
import com.jarv.domain.User;
import com.jarv.server.service.UserService;

    public class TestUser {
        public static void main(String[] args) {
            UserService userService = new UserServiceImpl();
            User user = new User("Admin", "Admin", "", "admin", "1234", Role.ADMIN);
            userService.insert(user);
            System.out.println("Usuario creado correctamente");
            DBConnection.shutdown();
        }
    }

