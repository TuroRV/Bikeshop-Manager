package com.jarv.server.dao.impl;

import com.jarv.domain.Bicycle;
import com.jarv.domain.Customer;
import com.jarv.server.DBConnection;
import com.jarv.server.dao.BicycleDAO;
import org.hibernate.Session;

import java.util.List;
import java.util.Optional;

public class BicycleDAOImpl implements BicycleDAO {

    @Override
    public Optional<Bicycle> findById(Long id) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            Bicycle bicycle = session.get(Bicycle.class, id);
            return Optional.ofNullable(bicycle);
        }
    }

    @Override
    public List<Bicycle> findAll() {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            return session.createQuery("from Bicycle b WHERE b.active = true",Bicycle.class).list();
        }
    }

    @Override
    public List<Bicycle> findAllIncludingInactive() {
        try (Session session = DBConnection.getSessionFactory().openSession()){
            return session.createQuery("from Bicycle",Bicycle.class).list();
        }
    }

    @Override
    public List<Bicycle> findByCustomer(Customer customer) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            return session.createQuery("FROM Bicycle b WHERE b.customer = :customer AND b.active = true",Bicycle.class).setParameter("customer",customer).list();
        }
    }

    @Override
    public boolean existsBySerialNumber(String serialNumber) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            List<Bicycle> results = session.createQuery("FROM Bicycle b WHERE b.serialNumber = :serial", Bicycle.class).setParameter("serial",serialNumber).getResultList();
            return !results.isEmpty();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public void insert(Bicycle bicycle) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.persist(bicycle);
            session.getTransaction().commit();
        } catch (Exception e) {
            System.out.println("Error al insertar bicicleta en base de datos");
            e.printStackTrace();
        }

    }

    @Override
    public void update(Bicycle bicycle) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.merge(bicycle);
            session.getTransaction().commit();
        } catch (Exception e) {
            System.out.println("Error al actualizar bicicleta en base de datos");
            e.printStackTrace();
        }

    }

    @Override
    public boolean delete(Bicycle bicycle) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            Bicycle existing = session.get(Bicycle.class, bicycle.getId());
            if (existing != null) {
                existing.setActive(false);
                session.flush();
            }
            session.getTransaction().commit();
            return true;
        } catch (Exception e) {
            System.out.println("Error al desactivar bicicleta en base de datos");
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean forceDelete(Bicycle bicycle) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.remove(session.merge(bicycle));
            session.getTransaction().commit();
            return true;
        } catch (Exception e) {
            System.out.println("Error al eliminar bicicleta permanentemente");
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public void deleteByCustomer(Customer customer) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.createMutationQuery("DELETE FROM Bicycle b WHERE b.customer.id = :customerId")
                    .setParameter("customerId", customer.getId())
                    .executeUpdate();
            session.getTransaction().commit();
        } catch (Exception e) {
            System.out.println("Error al eliminar bicicletas del cliente.");
            e.printStackTrace();
        }
    }
}
