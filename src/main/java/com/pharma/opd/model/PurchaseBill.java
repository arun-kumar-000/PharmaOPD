package com.pharma.opd.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@Table(name = "purchase_bills")
public class PurchaseBill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String invoiceNumber;
    private String supplierInvoiceNumber;

    @ManyToOne
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    private LocalDate purchaseDate;
    private Double subtotal;
    private Double gstAmount;
    private Double discountAmount;
    private Double netAmount;
    private Double paidAmount;
    private Double dueAmount;
    private String paymentMode; // CASH, CHEQUE, BANK_TRANSFER, CREDIT
    private String status; // PENDING, PARTIAL, PAID

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "purchaseBill")
    private List<PurchaseBillItem> items;

    private String invoiceImagePath;
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
