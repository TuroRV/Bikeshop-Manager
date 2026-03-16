package com.jarv.domain;

import jakarta.persistence.*;

import javax.swing.plaf.basic.BasicDesktopIconUI;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Table(name="work_orders")
@Entity
public class WorkOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="workorder_id")
    private Long id;
    private Bicycle bicycle;
    private User user;
    private LocalDateTime creationTime;
    private LocalDate estimatedDate;
    private int estimatedTime;
    private Status status;
}
