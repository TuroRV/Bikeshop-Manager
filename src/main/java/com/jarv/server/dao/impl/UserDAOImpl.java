package com.jarv.server.dao.impl;

import com.jarv.domain.User;
import com.jarv.server.DBConnection;
import com.jarv.server.dao.UserDAO;
import org.hibernate.Session;

import java.util.List;
import java.util.Optional;

public class UserDAOImpl implements UserDAO {
    @Override
    public Optional<User> findById(Long id) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            User user = session.get(User.class, id);
            return Optional.ofNullable(user);
        }
    }

    @Override
    public List<User> findAll() {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            return session.createQuery("from User", User.class).list();
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            return session.createQuery("FROM User u WHERE u.username = :username", User.class).setParameter("username", username).uniqueResultOptional();
        }
    }

    @Override
    public void insert(User user) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.persist(user);
            session.getTransaction().commit();
        } catch (Exception e) {
            System.out.println("Error guardando usuario en la base de datos");
            e.printStackTrace();
        }
    }

    @Override
    public void update(User user) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.merge(user);
            session.getTransaction().commit();
        } catch (Exception e) {
            System.out.println("Error actualizando usuario en la base de datos");
            e.printStackTrace();
        }

    }

    @Override
    public void delete(User user) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.remove(session.merge(user));
            session.getTransaction().commit();
        } catch (Exception e) {
            System.out.println("Error eliminando usuario en la base de datos");
            e.printStackTrace();
        }

    }
}
