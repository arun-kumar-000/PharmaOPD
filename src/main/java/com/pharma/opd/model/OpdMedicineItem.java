package com.pharma.opd.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "opd_medicine_items")
public class OpdMedicineItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "medicine_id")
    private Medicine medicine;

    private String medicineName; // Snapshot
    private Integer quantity;
    private Double unitPrice;
    private Double totalPrice;

    public void calculateTotal() {
        this.totalPrice = (unitPrice != null ? unitPrice : 0.0) * (quantity != null ? quantity : 0);
    }
}
