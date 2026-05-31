package com.pharma.opd.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "expenses")
public class Expense {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String category; // SALARY, RENT, UTILITIES, SUPPLIES, OTHER
    private String description;
    private Double amount;
    private LocalDate expenseDate;
    private String paymentMode;
    private String approvedBy;
    private String receiptPath;
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
