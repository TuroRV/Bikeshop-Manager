package com.jarv.server.dao.impl;

import com.jarv.domain.Customer;
import com.jarv.server.DBConnection;
import com.jarv.server.dao.CustomerDAO;
import org.hibernate.Session;

import java.util.List;
import java.util.Optional;

public class CustomerDAOImpl implements CustomerDAO {

    @Override
    public Optional<Customer> findById(Long id) {
        try (
                Session session = DBConnection.getSessionFactory().openSession();) {
            Customer customer = session.get(Customer.class, id);
            return Optional.ofNullable(customer);
        }
    }

    @Override
    public List<Customer> findByName(String name) {
        try (
                Session session = DBConnection.getSessionFactory().openSession();
        ) {
            String hql = "FROM Customer c WHERE lower(c.name) LIKE lower(:name)";
            List<Customer> customers = session.createQuery(hql, Customer.class)
                    .setParameter("name", "%" + name + "%")
                    .list();
            return customers;
        }
    }

    @Override
    public List<Customer> findByEmail(String email) {
        try (
                Session session = DBConnection.getSessionFactory().openSession();) {
            String hql = "FROM Customer c WHERE lower(c.email) LIKE lower(:email)";
            List<Customer> customers = session.createQuery(hql, Customer.class)
                    .setParameter("email", "%" + email + "%")
                    .list();
            return customers;
        }
    }

    @Override
    public List<Customer> findByPhoneNumber(String phoneNumber) {
        try (
                Session session = DBConnection.getSessionFactory().openSession();) {
            String hql = "FROM Customer c WHERE c.phoneNumber LIKE :phoneNumber";
            List<Customer> customers = session.createQuery(hql, Customer.class)
                    .setParameter("phoneNumber", phoneNumber).list();
            return customers;
        }
    }

    @Override
    public List<Customer> findAll() {
        try (
                Session session = DBConnection.getSessionFactory().openSession();) {
            return session.createQuery("FROM Customer", Customer.class).list();
        }
    }

    @Override
    public boolean existsByPhoneNumber(String phoneNumber, Long excludeId) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            String hql = excludeId != null
                    ? "SELECT COUNT(c) FROM Customer c WHERE c.phoneNumber = :phoneNumber AND c.id != :excludeId"
                    : "SELECT COUNT(c) FROM Customer c WHERE c.phoneNumber = :phoneNumber";
            var query = session.createQuery(hql, Long.class).setParameter("phoneNumber", phoneNumber);
            if (excludeId != null) {
                query.setParameter("excludeId", excludeId);
            }
            return query.uniqueResult() > 0;
        }
    }

    @Override
    public boolean existsByEmail(String email, Long excludeId) {
        try (
                Session session = DBConnection.getSessionFactory().openSession()) {
            String hql = excludeId != null
                    ? "SELECT COUNT(c) FROM Customer c WHERE c.email = :email AND c.id != :excludeId"
                    : "SELECT COUNT(c) FROM Customer c WHERE c.email = :email";
            var query = session.createQuery(hql, Long.class).setParameter("email", email);
            if (excludeId != null) {
                query.setParameter("excludeId", excludeId);
            }
            return query.uniqueResult() > 0;
        }
    }

    @Override
    public void insert(Customer customer) {
        try (
                Session session = DBConnection.getSessionFactory().openSession();) {
            session.beginTransaction();
            session.persist(customer);
            session.getTransaction().commit();
        } catch (Exception e) {
            System.out.println("Error al insertar el cliente en la base de datos.");
            e.printStackTrace();
        }
    }

    @Override
    public void update(Customer customer) {
        try (
                Session session = DBConnection.getSessionFactory().openSession();) {
            session.beginTransaction();
            session.merge(customer);
            session.getTransaction().commit();
        } catch (Exception e) {
            System.out.println("Error al actualizar el cliente en la base de datos.");
            e.printStackTrace();
        }

    }

    @Override
    public void delete(Customer customer) {
        try (
                Session session = DBConnection.getSessionFactory().openSession();) {
            session.beginTransaction();
            session.remove(session.merge(customer)); // Se maneja el que el objeto esté desacoplado de la sesión de Hibernate
            session.getTransaction().commit();
        } catch (Exception e) {
            System.out.println("Error al eliminar el cliente en la base de datos.");
            e.printStackTrace();
        }

    }
}
