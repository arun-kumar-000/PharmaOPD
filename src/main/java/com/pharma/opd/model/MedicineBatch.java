package com.pharma.opd.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "medicine_batches")
public class MedicineBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "medicine_id", nullable = false)
    private Medicine medicine;

    private String batchNumber;
    private LocalDate manufacturingDate;
    private LocalDate expiryDate;

    // Quantity (can go negative to zero on returns)
    private Integer quantity = 0;
    private Integer freeQuantity = 0;

    // Pricing snapshot
    private Double purchasePrice;
    private Double mrp;
    private Double salePrice;

    // GST
    private Double gstPercent;

    // Linked purchase bill
    private Long purchaseBillId;
    private String invoiceNumber;

    @ManyToOne
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    private boolean active = true;
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Total saleable stock
    public int totalStock() {
        return (quantity != null ? quantity : 0) + (freeQuantity != null ? freeQuantity : 0);
    }
}
