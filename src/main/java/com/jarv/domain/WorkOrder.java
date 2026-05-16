package com.jarv.domain;

import jakarta.persistence.*;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Table(name = "work_orders")
@Entity
public class WorkOrder implements Serializable {

    @Serial
    private static final long serialVersionUID = 2L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "workorder_id")
    private Long id;
    @ManyToOne
    @JoinColumn(name = "bicycle_id", nullable = true)
    private Bicycle bicycle;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    private LocalDateTime creationTime;
    private LocalDate estimatedDate;
    private int estimatedTime;
    @Enumerated(EnumType.STRING)
    private Status status;
    private String comments;
    private BigDecimal totalPrice;
    @OneToMany(mappedBy = "workOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkOrderLine> lines = new ArrayList<>();
    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    @Version
    private int version;

    public WorkOrder() {
    }

    public WorkOrder(Customer customer, Bicycle bicycle, User user, LocalDate estimatedDate, String comments) {
        this.customer = customer;
        this.bicycle = bicycle;
        this.user = user;
        this.creationTime = LocalDateTime.now();
        this.estimatedDate = estimatedDate;
        this.estimatedTime = 0;
        this.status = Status.CREATED;
        this.comments = comments;
        this.totalPrice = BigDecimal.ZERO;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Bicycle getBicycle() {
        return bicycle;
    }

    public void setBicycle(Bicycle bicycle) {
        this.bicycle = bicycle;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDateTime getCreationTime() {
        return creationTime;
    }

    public void setCreationTime(LocalDateTime creationTime) {
        this.creationTime = creationTime;
    }

    public LocalDate getEstimatedDate() {
        return estimatedDate;
    }

    public void setEstimatedDate(LocalDate estimatedDate) {
        this.estimatedDate = estimatedDate;
    }

    public int getEstimatedTime() {
        return estimatedTime;
    }

    public void setEstimatedTime(int estimatedTime) {
        this.estimatedTime = estimatedTime;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public List<WorkOrderLine> getLines() {
        return lines;
    }

    public void setLines(List<WorkOrderLine> lines) {
        this.lines = lines;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public int getVersion() {
        return version;
    }

    @Override
    public String toString() {
        return "WorkOrder{" +
                "id=" + id +
                ", bicycle=" + bicycle +
                ", user=" + user +
                ", creationTime=" + creationTime +
                ", estimatedDate=" + estimatedDate +
                ", estimatedTime=" + estimatedTime +
                ", status=" + status +
                ", comments='" + comments + '\'' +
                ", totalPrice=" + totalPrice +
                ", lines=" + lines +
                ", customer=" + customer +
                '}';
    }
}
