package com.jarv.server.service.impl;

import com.jarv.domain.Piece;
import com.jarv.domain.Status;
import com.jarv.domain.WorkOrder;
import com.jarv.domain.WorkOrderLine;
import com.jarv.server.dao.PieceDAO;
import com.jarv.server.dao.WorkOrderDAO;
import com.jarv.server.dao.WorkOrderLineDAO;
import com.jarv.server.dao.impl.PieceDAOImpl;
import com.jarv.server.dao.impl.WorkOrderDAOImpl;
import com.jarv.server.dao.impl.WorkOrderLineDAOImpl;
import com.jarv.server.service.WorkOrderLineService;

import java.util.List;
import java.util.Optional;

public class WorkOrderLineServiceImpl implements WorkOrderLineService {

    private final WorkOrderLineDAO workOrderLineDAO = new WorkOrderLineDAOImpl();
    private final PieceDAO pieceDAO = new PieceDAOImpl();
    private final WorkOrderDAO workOrderDAO = new WorkOrderDAOImpl();

    @Override
    public Optional<WorkOrderLine> findById(Long id) {
        return workOrderLineDAO.findById(id);
    }

    @Override
    public List<WorkOrderLine> findByWorkOrder(WorkOrder workOrder) {
        return workOrderLineDAO.findByWorkOrder(workOrder);
    }

    @Override
    public void insert(WorkOrderLine workOrderLine) {
        Optional<WorkOrder> parentWo = workOrderDAO.findById(workOrderLine.getWorkOrder().getId());
        if (parentWo.isEmpty()){
            throw new IllegalStateException("El encargo ya no existe.");
        }
        if (parentWo.get().getStatus() == Status.FINISHED) {
            throw new IllegalStateException("No se pueden añadir piezas o prestaciones a un encargo terminado.");
        }
        workOrderLineDAO.insert(workOrderLine);
    }

    @Override
    public void update(WorkOrderLine workOrderLine) {
        Optional<WorkOrder> parentWo = workOrderDAO.findById(workOrderLine.getWorkOrder().getId());
        if (parentWo.isEmpty()){
            throw new IllegalStateException("El encargo ya no existe.");
        }
        if (parentWo.get().getStatus() == Status.FINISHED) {
            throw new IllegalStateException("No se pueden modificar piezas o prestaciones en un encargo terminado.");
        }
        if (workOrderLine.getPiece() != null) {
            Optional<WorkOrderLine> existing = workOrderLineDAO.findById(workOrderLine.getId());
            if (existing.isPresent()) {
                int oldQuantity = existing.get().getQuantity();
                int newQuantity = workOrderLine.getQuantity();
                int diff = newQuantity - oldQuantity;

                if (diff != 0) {
                    Optional<Piece> pieceOpt = pieceDAO.findById(workOrderLine.getPiece().getId());
                    if (diff > 0) {
                        if (pieceOpt.isEmpty() || pieceOpt.get().getStock() < diff) {
                            throw new IllegalStateException("Sin stock disponible para esta pieza.");
                        }
                        pieceOpt.get().setStock(pieceOpt.get().getStock() - diff);
                    } else {
                        pieceOpt.ifPresent(p -> p.setStock(p.getStock() + Math.abs(diff)));
                    }
                    pieceOpt.ifPresent(pieceDAO::update);
                }
            }
        }
        workOrderLineDAO.update(workOrderLine);
    }

    @Override
    public void delete(WorkOrderLine workOrderLine) {
        Optional<WorkOrder> parentWo = workOrderDAO.findById(workOrderLine.getWorkOrder().getId());
        if (parentWo.isEmpty()){
            throw new IllegalStateException("El encargo ya no existe.");
        }
        if (parentWo.get().getStatus() == Status.FINISHED) {
            throw new IllegalStateException("No se pueden eliminar piezas o prestaciones a un encargo terminado.");
        }
        workOrderLineDAO.delete(workOrderLine);
    }
}
