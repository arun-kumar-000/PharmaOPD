package com.pharma.opd.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@Table(name = "sales")
public class Sale {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String invoiceNumber;
    private LocalDateTime saleDate;

    @ManyToOne
    private Patient patient;

    private Double totalAmount;
    private String paymentMode;

    @OneToMany(cascade = CascadeType.ALL)
    private List<SaleItem> items;

    @PrePersist
    protected void onCreate() {
        saleDate = LocalDateTime.now();
    }
}
