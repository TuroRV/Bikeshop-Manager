package com.jarv.server.dao.impl;

import com.jarv.domain.WorkOrder;
import com.jarv.domain.WorkOrderLine;
import com.jarv.server.DBConnection;
import com.jarv.server.dao.WorkOrderLineDAO;
import org.hibernate.Session;

import java.util.List;
import java.util.Optional;

public class WorkOrderLineDAOImpl implements WorkOrderLineDAO {
    @Override
    public Optional<WorkOrderLine> findById(Long id) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            WorkOrderLine workOrderLine = session.get(WorkOrderLine.class, id);
            return Optional.ofNullable(workOrderLine);
        }
    }

    @Override
    public List<WorkOrderLine> findByWorkOrder(WorkOrder workOrder) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            return session.createQuery("FROM WorkOrderLine w WHERE w.workOrder = :workOrder", WorkOrderLine.class).setParameter("workOrder", workOrder).list();
        }
    }

    @Override
    public void insert(WorkOrderLine workOrderLine) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.persist(workOrderLine);
            session.getTransaction().commit();
        } catch (Exception ex) {
            System.out.println("Error guardando la workOrderLine en base de datos");
            ex.printStackTrace();
        }
    }

    @Override
    public void update(WorkOrderLine workOrderLine) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.merge(workOrderLine);
            session.getTransaction().commit();
        } catch (Exception ex) {
            System.out.println("Error actualizando la workOrderLine en base de datos");
            ex.printStackTrace();
        }
    }

    @Override
    public void delete(WorkOrderLine workOrderLine) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.remove(session.merge(workOrderLine));
            session.getTransaction().commit();
        } catch (Exception ex) {
            System.out.println("Error eliminando la workOrderLine en base de datos");
            ex.printStackTrace();
        }

    }
}
