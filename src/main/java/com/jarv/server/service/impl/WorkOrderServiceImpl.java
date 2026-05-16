package com.jarv.server.service.impl;

import com.jarv.domain.*;
import com.jarv.server.dao.PieceDAO;
import com.jarv.server.dao.WorkOrderDAO;
import com.jarv.server.dao.impl.PieceDAOImpl;
import com.jarv.server.dao.impl.WorkOrderDAOImpl;
import com.jarv.server.service.WorkOrderService;
import com.jarv.util.EmailService;

import javax.swing.text.html.Option;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class WorkOrderServiceImpl implements WorkOrderService {


    private final WorkOrderDAO workOrderDAO = new WorkOrderDAOImpl();
    private final PieceDAO pieceDAO = new PieceDAOImpl();

    @Override
    public Optional<WorkOrder> findById(Long id) {
        return workOrderDAO.findById(id);
    }

    @Override
    public List<WorkOrder> findAll() {
        return workOrderDAO.findAll();
    }

    @Override
    public List<WorkOrder> findByCustomer(Customer customer) {
        return workOrderDAO.findByCustomer(customer);
    }

    @Override
    public List<WorkOrder> findByDate(LocalDate date) {
        return workOrderDAO.findByDate(date);
    }

    @Override
    public List<WorkOrder> findByStatus(Status status) {
        return workOrderDAO.findByStatus(status);
    }

    @Override
    public List<WorkOrder> findByBicycle(Bicycle bicycle) {
        return workOrderDAO.findByBicycle(bicycle);
    }

    @Override
    public void insert(WorkOrder workOrder) {
        workOrderDAO.insert(workOrder);
        String email = workOrder.getCustomer().getEmail();
        String subject = "Nuevo encargo registrado - Bikeshop Manager";
        String body = "Estimad@ " + workOrder.getCustomer().getName() + ",\n\n"
                + "Se ha registrado su encargo con referencia #" + workOrder.getId() + ".\n\n"
                + "Fecha estimada de entrega: " + workOrder.getEstimatedDate() + ".\n\n"
                + "Recibirá un nuevo correo informativo en cuanto el encargo esté listo. \n\n"
                + "Gracias por confiar en nosotros.";
        EmailService.sendAsync(email, subject, body);
    }

    @Override
    public void update(WorkOrder workOrder) {
        workOrderDAO.update(workOrder);
    }

    @Override
    public void delete(WorkOrder workOrder) {
        workOrderDAO.delete(workOrder);
    }

    @Override
    public void detachBicycle(Bicycle bicycle) {
        workOrderDAO.detachBicycle(bicycle);
    }

    @Override
    public void addLine(WorkOrder workOrder, WorkOrderLine workOrderLine) {

        if (workOrderLine.getPiece() != null) {
            Optional<Piece> pieceOpt = pieceDAO.findById(workOrderLine.getPiece().getId());
            if (pieceOpt.isEmpty() || pieceOpt.get().getStock() <= 0) {
                throw new IllegalStateException("Sin stock disponible para esta pieza");
            }
            Piece piece = pieceOpt.get();
            piece.setStock(piece.getStock() - 1);
            pieceDAO.update(piece);
        }

        Optional<WorkOrder> freshWorkOrder = workOrderDAO.findById(workOrder.getId());
        if (freshWorkOrder.isEmpty()) return;
        WorkOrder wo = freshWorkOrder.get();
        workOrderLine.setWorkOrder(wo);
        wo.getLines().add(workOrderLine);
        wo.setEstimatedTime(wo.getEstimatedTime() + workOrderLine.getTime());
        wo.setTotalPrice(wo.getTotalPrice().add(
                workOrderLine.getUnitPrice().multiply(BigDecimal.valueOf(workOrderLine.getQuantity()))));
        workOrderDAO.update(wo);
    }

    @Override
    public void removeLine(WorkOrder workOrder, WorkOrderLine workOrderLine) {

        if (workOrderLine.getPiece() != null) {
            Optional<Piece> pieceOpt = pieceDAO.findById(workOrderLine.getPiece().getId());
            if (pieceOpt.isEmpty()) return;
            Piece piece = pieceOpt.get();
            piece.setStock(piece.getStock() + workOrderLine.getQuantity());
            pieceDAO.update(piece);
        }

        Optional<WorkOrder> freshWorkOrder = workOrderDAO.findById(workOrder.getId());
        if (freshWorkOrder.isEmpty()) return;
        WorkOrder wo = freshWorkOrder.get();
        wo.getLines().removeIf(l -> l.getId().equals(workOrderLine.getId()));
        wo.setEstimatedTime(wo.getEstimatedTime() - workOrderLine.getTime());
        wo.setTotalPrice(wo.getTotalPrice().subtract(
                workOrderLine.getUnitPrice().multiply(BigDecimal.valueOf(workOrderLine.getQuantity()))));
        workOrderDAO.update(wo);
    }

    @Override
    public void changeStatus(WorkOrder workOrder, Status status) {
        if (!workOrder.getStatus().equals(status)) {
            workOrder.setStatus(status);
            workOrderDAO.update(workOrder);
            if (status == Status.FINISHED) {
                String email = workOrder.getCustomer().getEmail();
                String subject = "Su reparación está lista - Bikeshop Manager";
                String body = "Estimad@ " + workOrder.getCustomer().getName() + ",\n\n"
                        + "Su encargo con referencia #" + workOrder.getId() + " está listo para recoger.\n\n"
                        + "Gracias por confiar en nosotros.";
                EmailService.sendAsync(email, subject, body);
            }
        }
    }

    @Override
    public void detachBicyclesByCustomer(Customer deletedCustomer) {
        workOrderDAO.detachBicyclesByCustomer(deletedCustomer);
    }

    @Override
    public void deleteByCustomer(Customer deletedCustomer) {
        workOrderDAO.deleteByCustomer(deletedCustomer);
    }
}
