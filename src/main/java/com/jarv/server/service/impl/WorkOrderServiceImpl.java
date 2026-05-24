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
import java.time.format.DateTimeFormatter;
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

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String body = "Estimad@ " + workOrder.getCustomer().getName() + ",\n\n"
                + "Se ha registrado su encargo con referencia #" + workOrder.getId() + ".\n\n"
                + "Fecha estimada de entrega: " + workOrder.getEstimatedDate().format(formatter) + ".\n\n"
                + "Recibirá un nuevo correo informativo en cuanto el encargo esté listo. \n\n"
                + "Gracias por confiar en nosotros.";
        EmailService.sendAsync(email, subject, body);
    }

    @Override
    public void update(WorkOrder workOrder) {
        Optional<WorkOrder> freshWo = workOrderDAO.findById(workOrder.getId());
        if (freshWo.isEmpty()) {
            throw new IllegalStateException("El encargo ya no existe.");
        }

        WorkOrder fresh = freshWo.get();

        fresh.setBicycle(workOrder.getBicycle());
        fresh.setEstimatedDate(workOrder.getEstimatedDate());
        fresh.setComments(workOrder.getComments());

        workOrderDAO.update(fresh);
    }

    @Override
    public void delete(WorkOrder workOrder) {
        Optional<WorkOrder> freshOpt = workOrderDAO.findById(workOrder.getId());
        if (freshOpt.isEmpty()) {
            throw new IllegalStateException("El encargo ya no existe o ha sido borrado por otro usuario.");
        }

        WorkOrder fresh = freshOpt.get();

        for (WorkOrderLine line : fresh.getLines()) {
            if (line.getPiece() != null) {
                Optional<Piece> pieceOpt = pieceDAO.findById(line.getPiece().getId());
                if (pieceOpt.isPresent()) {
                    Piece piece = pieceOpt.get();
                    piece.setStock(piece.getStock() + line.getQuantity());
                    pieceDAO.update(piece);
                }
            }
        }

        workOrderDAO.delete(fresh);
    }

    @Override
    public void detachBicycle(Bicycle bicycle) {
        workOrderDAO.detachBicycle(bicycle);
    }

    @Override
    public void addLine(WorkOrder workOrder, WorkOrderLine workOrderLine) {

        Optional<WorkOrder> freshWorkOrder = workOrderDAO.findById(workOrder.getId());
        if (freshWorkOrder.isEmpty()) {
            throw new IllegalStateException("El encargo ya no existe.");
        }

        if (freshWorkOrder.get().getStatus() == Status.FINISHED) {
            throw new IllegalStateException("No se pueden añadir piezas o prestaciones a un encargo terminado");
        }

        if (workOrderLine.getPiece() != null) {
            Optional<Piece> pieceOpt = pieceDAO.findById(workOrderLine.getPiece().getId());
            if (pieceOpt.isEmpty() || pieceOpt.get().getStock() <= 0) {
                throw new IllegalStateException("Sin stock disponible para esta pieza");
            }
            Piece piece = pieceOpt.get();
            piece.setStock(piece.getStock() - 1);
            pieceDAO.update(piece);
        }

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

        Optional<WorkOrder> freshWorkOrder = workOrderDAO.findById(workOrder.getId());
        if (freshWorkOrder.isEmpty()) {
            throw new IllegalStateException("El encargo ya no existe.");
        }

        if (freshWorkOrder.get().getStatus() == Status.FINISHED) {
            throw new IllegalStateException("No se pueden eliminar piezas o prestaciones de un encargo terminado");
        }

        if (workOrderLine.getPiece() != null) {
            Optional<Piece> pieceOpt = pieceDAO.findById(workOrderLine.getPiece().getId());
            if (pieceOpt.isEmpty()) return;
            Piece piece = pieceOpt.get();
            piece.setStock(piece.getStock() + workOrderLine.getQuantity());
            pieceDAO.update(piece);
        }

        WorkOrder wo = freshWorkOrder.get();
        wo.getLines().removeIf(l -> l.getId().equals(workOrderLine.getId()));
        wo.setEstimatedTime(wo.getEstimatedTime() - workOrderLine.getTime());
        wo.setTotalPrice(wo.getTotalPrice().subtract(
                workOrderLine.getUnitPrice().multiply(BigDecimal.valueOf(workOrderLine.getQuantity()))));
        workOrderDAO.update(wo);
    }

    @Override
    public void changeStatus(WorkOrder workOrder, Status nextStatus) {
        Optional<WorkOrder> fresh = workOrderDAO.findById(workOrder.getId());
        if (fresh.isEmpty()) {
            throw new IllegalStateException("El encargo ya no existe.");
        }

        WorkOrder wo = fresh.get();
        Status currentStatus = wo.getStatus();

        if (currentStatus.equals(nextStatus)) {
            throw new IllegalStateException("El encargo ya tiene este estado.");
        }

        if (nextStatus == Status.IN_REPAIR && currentStatus != Status.CREATED) {
            throw new IllegalStateException("No se puede poner en reparación. El estado actual real es '" + currentStatus.getDisplayName() + "'. Usa el botón Actualizar.");
        }

        if (nextStatus == Status.FINISHED && currentStatus != Status.IN_REPAIR) {
            throw new IllegalStateException("No se puede terminar. El estado actual real es '" + currentStatus.getDisplayName() + "'. Usa el botón Actualizar.");
        }

        wo.setStatus(nextStatus);
        workOrderDAO.update(wo);

        if (nextStatus == Status.FINISHED) {
            EmailService.sendAsync(wo.getCustomer().getEmail(),
                    "Tu encargo está listo - Bikeshop Manager",
                    "Hola " + wo.getCustomer().getName() + ",\n\n"
                            + "Tu encargo con referencia #" + wo.getId() + " está listo para recoger.\n\n"
                            + "¡Te esperamos!");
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
