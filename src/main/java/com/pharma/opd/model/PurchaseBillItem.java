package com.pharma.opd.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Data
@Table(name = "purchase_bill_items")
public class PurchaseBillItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "purchase_bill_id")
    private PurchaseBill purchaseBill;

    @ManyToOne
    @JoinColumn(name = "medicine_id")
    private Medicine medicine;

    private String batchNumber;
    private LocalDate expiryDate;
    private Integer quantity;
    private Integer freeQuantity;
    private Double purchasePrice;
    private Double discountPercent;
    private Double gstPercent;
    private Double amount;
}
