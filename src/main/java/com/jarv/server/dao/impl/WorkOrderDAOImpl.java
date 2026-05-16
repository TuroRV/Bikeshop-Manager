package com.jarv.server.dao.impl;

import com.jarv.domain.Bicycle;
import com.jarv.domain.Customer;
import com.jarv.domain.Status;
import com.jarv.domain.WorkOrder;
import com.jarv.server.DBConnection;
import com.jarv.server.dao.WorkOrderDAO;
import org.hibernate.Session;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class WorkOrderDAOImpl implements WorkOrderDAO {

    @Override
    public Optional<WorkOrder> findById(Long id) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            WorkOrder workOrder = session.createQuery(
                            "SELECT wo FROM WorkOrder wo LEFT JOIN FETCH wo.lines WHERE wo.id = :id",
                            WorkOrder.class)
                    .setParameter("id", id)
                    .uniqueResult();
            return Optional.ofNullable(workOrder);
        }
    }

    @Override
    public List<WorkOrder> findAll() {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            return session.createQuery("FROM WorkOrder", WorkOrder.class).list();
        }
    }

    @Override
    public List<WorkOrder> findByCustomer(Customer customer) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            return session.createQuery("FROM WorkOrder w WHERE w.customer = :customer", WorkOrder.class).setParameter("customer", customer).list();
        }
    }

    @Override
    public List<WorkOrder> findByBicycle(Bicycle bicycle) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            return session.createQuery("FROM WorkOrder w WHERE w.bicycle = :bicycle", WorkOrder.class).setParameter("bicycle", bicycle).list();
        }
    }

    @Override
    public List<WorkOrder> findByStatus(Status status) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            return session.createQuery("FROM WorkOrder w WHERE w.status = :status", WorkOrder.class).setParameter("status", status).list();
        }
    }

    @Override
    public List<WorkOrder> findByDate(LocalDate date) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            return session.createQuery("FROM WorkOrder w WHERE w.estimatedDate = :date", WorkOrder.class).setParameter("date", date).list();
        }
    }

    @Override
    public void insert(WorkOrder workOrder) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.persist(workOrder);
            session.getTransaction().commit();
        } catch (Exception e) {
            System.out.println("Error al guardar la workOrder en base de datos");
            e.printStackTrace();
        }

    }

    @Override
    public void update(WorkOrder workOrder) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.merge(workOrder);
            session.getTransaction().commit();
        } catch (Exception e) {
            System.out.println("Error al actualizar la workOrder en base de datos");
            e.printStackTrace();
        }
    }

    @Override
    public void delete(WorkOrder workOrder) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.remove(session.merge(workOrder));
            session.getTransaction().commit();
        } catch (Exception e) {
            System.out.println("Error al eliminar la workOrder en base de datos");
            e.printStackTrace();
        }
    }
    @Override
    public void detachBicycle(Bicycle bicycle) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.createMutationQuery("UPDATE WorkOrder w SET w.bicycle = null WHERE w.bicycle = :bicycle")
                    .setParameter("bicycle", bicycle)
                    .executeUpdate();
            session.getTransaction().commit();
        } catch (Exception e) {
            System.out.println("Error al desvincular bicicleta de encargos");
            e.printStackTrace();
        }
    }

    @Override
    public void detachBicyclesByCustomer(Customer customer) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.createMutationQuery("UPDATE WorkOrder w SET w.bicycle = null WHERE w.customer = :customer").setParameter("customer", customer).executeUpdate();
            session.getTransaction().commit();
        } catch (Exception e) {
            System.out.println("Error al desvincular bicicleta de encargos del cliente.");
            e.printStackTrace();
        }

    }

    @Override
    public void deleteByCustomer(Customer customer) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            List<WorkOrder> workOrders = session.createQuery("FROM WorkOrder w WHERE w.customer = :customer", WorkOrder.class).setParameter("customer",customer).list();
            for (WorkOrder workOrder : workOrders) {
                session.remove(workOrder);
            }
            session.getTransaction().commit();
        } catch (Exception e) {
            System.out.println("Error al eliminar los encargos del cliente.");
            e.printStackTrace();
        }

    }
}
