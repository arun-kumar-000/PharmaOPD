package com.pharma.opd.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "sale_items")
public class SaleItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Medicine medicine;

    private Integer quantity;
    private Double rate;
    private Double amount;
}
