package com.pharma.opd.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Data
@Table(name = "sale_items")
public class SaleItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "sale_id")
    private Sale sale;

    @ManyToOne
    @JoinColumn(name = "medicine_id")
    private Medicine medicine;

    private String medicineName;
    private String batchNumber;
    private LocalDate expiryDate;

    private Integer quantity;
    private Double mrp;
    private Double unitRate;
    private Double discountPercent = 0.0;
    private Double discountAmount = 0.0;
    private Double taxableAmount = 0.0;

    private Double gstPercent = 0.0;
    private Double gstAmount = 0.0;
    private Double cgstAmount = 0.0;
    private Double sgstAmount = 0.0;
    private Double igstAmount = 0.0;

    private Double amount = 0.0; // Total after taxes

    public void calculateAmounts(String gstType) {
        double gross = (quantity != null ? quantity : 0) * (unitRate != null ? unitRate : 0);
        this.discountAmount = round(gross * (discountPercent != null ? discountPercent : 0) / 100.0);
        this.taxableAmount = round(gross - discountAmount);

        this.gstAmount = round(taxableAmount * (gstPercent != null ? gstPercent : 0) / 100.0);

        if ("IGST".equals(gstType)) {
            this.igstAmount = gstAmount;
            this.cgstAmount = 0.0;
            this.sgstAmount = 0.0;
        } else {
            this.igstAmount = 0.0;
            this.cgstAmount = round(gstAmount / 2.0);
            this.sgstAmount = round(gstAmount / 2.0);
        }

        this.amount = round(taxableAmount + gstAmount);
    }

    private double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
