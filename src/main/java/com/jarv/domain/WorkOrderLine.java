package com.jarv.domain;

import jakarta.persistence.*;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Table(name = "work_order_lines")
@Entity
public class WorkOrderLine implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "work_order_line_id")
    private Long id;
    @ManyToOne
    @JoinColumn(name = "workorder_id")
    private WorkOrder workOrder;
    @ManyToOne
    @JoinColumn(name = "piece_id")
    private Piece piece;
    @ManyToOne
    @JoinColumn(name = "labor_id")
    private Labor labor;
    private int quantity;
    private BigDecimal unitPrice;
    private int time;

    public WorkOrderLine() {
    }

    public WorkOrderLine(WorkOrder workOrder, Piece piece, int quantity) {
        this.workOrder = workOrder;
        this.piece = piece;
        this.quantity = quantity;
        this.unitPrice = piece.getPrice();
        this.time = 0;
    }

    public WorkOrderLine(WorkOrder workOrder, Labor labor, int quantity) {
        this.workOrder = workOrder;
        this.labor = labor;
        this.quantity = quantity;
        this.unitPrice = labor.getPrice();
        this.time = labor.getStandardTime();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public WorkOrder getWorkOrder() {
        return workOrder;
    }

    public void setWorkOrder(WorkOrder workOrder) {
        this.workOrder = workOrder;
    }

    public Piece getPiece() {
        return piece;
    }

    public void setPiece(Piece piece) {
        this.piece = piece;
    }

    public Labor getLabor() {
        return labor;
    }

    public void setLabor(Labor labor) {
        this.labor = labor;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public int getTime() {
        return time;
    }

    public void setTime(int time) {
        this.time = time;
    }

    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public String toString() {
        return "WorkOrderLine{" +
                "id=" + id +
                ", workOrder=" + workOrder +
                ", piece=" + piece +
                ", labor=" + labor +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", time=" + time +
                '}';
    }
}
