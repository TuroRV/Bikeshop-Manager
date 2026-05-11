package com.jarv.server.dao.impl;

import com.jarv.domain.Labor;
import com.jarv.server.DBConnection;
import com.jarv.server.dao.LaborDAO;
import org.hibernate.Session;

import java.util.List;
import java.util.Optional;

public class LaborDAOImpl implements LaborDAO {
    @Override
    public Optional<Labor> findById(Long id) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            Labor labor = session.get(Labor.class, id);
            return Optional.ofNullable(labor);
        }
    }

    @Override
    public List<Labor> findByName(String name) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            return session.createQuery("from Labor l where lower(l.name) LIKE lower(:name) AND l.active = true", Labor.class).setParameter("name", "%" + name + "%")
                    .list();
        }
    }

    @Override
    public List<Labor> findAll() {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            return session.createQuery("from Labor l where l.active = true", Labor.class).list();
        }
    }

    @Override
    public void insert(Labor labor) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.persist(labor);
            session.getTransaction().commit();
        } catch (Exception ex) {
            System.out.println("Error guardando mano de obra en base de datos");
            ex.printStackTrace();
        }

    }

    @Override
    public void update(Labor labor) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.merge(labor);
            session.getTransaction().commit();
        } catch (Exception ex) {
            System.out.println("Error actualizando mano de obra en base de datos");
            ex.printStackTrace();
        }

    }

    @Override
    public void delete(Labor labor) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            Labor existing = session.get(Labor.class, labor.getId());
            if (existing != null) {
                if (hasLines(labor)) {
                    existing.setActive(false);
                } else {
                    session.remove(existing);
                }
                session.flush();
            }
            session.getTransaction().commit();
        } catch (Exception ex) {
            System.out.println("Error eliminando mano de obra en base de datos");
            ex.printStackTrace();
        }

    }

    @Override
    public boolean hasLines(Labor labor) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            Long count = session.createQuery("SELECT COUNT(l) FROM WorkOrderLine l WHERE l.labor.id = :id", Long.class).setParameter("id", labor.getId()).uniqueResult();
            return count != null && count > 0;
        }
    }
}
