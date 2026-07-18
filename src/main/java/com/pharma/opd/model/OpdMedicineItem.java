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

    private String medicineName; // Snapshot of name
    private String batchNumber; // Selected batch
    private Long batchId; // FK for traceability

    // Pricing snapshot at time of sale
    private Double mrp;
    private Double purchasePrice;
    private Double gstPercent;
    private Double unitPrice; // Actual selling price per unit
    private Double discountPct; // Per-item discount %
    private Double discountAmount; // Computed discount value

    private Integer quantity;
    private Double totalPrice; // After discount

    public void calculateTotal() {
        double base = (unitPrice != null ? unitPrice : 0.0) * (quantity != null ? quantity : 0);
        double disc = 0.0;
        if (discountPct != null && discountPct > 0) {
            disc = base * discountPct / 100.0;
        }
        this.discountAmount = disc;
        this.totalPrice = Math.max(0, base - disc);
    }
}
