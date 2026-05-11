package com.jarv.server.service.impl;

import com.jarv.domain.Piece;
import com.jarv.domain.WorkOrder;
import com.jarv.domain.WorkOrderLine;
import com.jarv.server.dao.PieceDAO;
import com.jarv.server.dao.WorkOrderLineDAO;
import com.jarv.server.dao.impl.PieceDAOImpl;
import com.jarv.server.dao.impl.WorkOrderLineDAOImpl;
import com.jarv.server.service.WorkOrderLineService;

import java.util.List;
import java.util.Optional;

public class WorkOrderLineServiceImpl implements WorkOrderLineService {

    private final WorkOrderLineDAO workOrderLineDAO = new WorkOrderLineDAOImpl();
    private final PieceDAO pieceDAO = new PieceDAOImpl();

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
        workOrderLineDAO.insert(workOrderLine);
    }

    @Override
    public void update(WorkOrderLine workOrderLine) {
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
        workOrderLineDAO.delete(workOrderLine);
    }
}
