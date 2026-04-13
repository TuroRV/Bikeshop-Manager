package com.jarv.server.service.impl;

import com.jarv.domain.User;
import com.jarv.server.dao.UserDAO;
import com.jarv.server.dao.impl.UserDAOImpl;
import com.jarv.server.service.UserService;
import com.jarv.util.PasswordUtils;
import org.mindrot.jbcrypt.BCrypt;

import java.util.List;
import java.util.Optional;

public class UserServiceImpl implements UserService {

    private final UserDAO userDAO = new UserDAOImpl();

    @Override
    public Optional<User> findById(Long id) {
        return userDAO.findById(id);
    }

    @Override
    public List<User> findAll() {
        return userDAO.findAll();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userDAO.findByUsername(username);
    }

    @Override
    public boolean validateLogin(String username, String password) {
        Optional<User> user = userDAO.findByUsername(username);
        return user.isPresent() && PasswordUtils.checkPassword(password,user.get().getHashedPassword());
    }

    @Override
    public void insert(User user) {
        user.setHashedPassword(PasswordUtils.hashPassword(user.getHashedPassword()));
        userDAO.insert(user);
    }

    @Override
    public void update(User user) {
        userDAO.update(user);
    }

    @Override
    public void delete(User user) {
        userDAO.delete(user);
    }
}
