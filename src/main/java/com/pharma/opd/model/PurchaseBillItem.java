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

    private String medicineName; // Snapshot at time of purchase
    private String hsnCode;

    // Batch & Expiry
    private String batchNumber;
    private LocalDate manufacturingDate;
    private LocalDate expiryDate;

    // Quantities
    private Integer quantity;
    private Integer freeQuantity; // Bonus qty (not charged)

    // Pricing per unit
    private Double purchasePrice; // Unit purchase rate (excl. GST)
    private Double mrp; // MRP per unit
    private Double salePrice; // Proposed sale price

    // Tax & Discount
    private Double discountPercent;
    private Double discountAmount;

    // GST --- type is set by bill header (CGST_SGST or IGST)
    private String gstType; // "CGST_SGST" or "IGST"
    private Double gstPercent; // Total GST % (e.g. 12)
    private Double cgstPercent; // Half of gstPercent for intra-state
    private Double sgstPercent; // Half of gstPercent for intra-state
    private Double igstPercent; // Full gstPercent for inter-state

    private Double gstAmount; // Total GST on this line
    private Double cgstAmount;
    private Double sgstAmount;
    private Double igstAmount;

    // Totals
    private Double taxableAmount; // Amount after discount, before GST
    private Double amount; // Final line total (taxable + GST)

    public void calculateAmounts() {
        int qty = quantity != null ? quantity : 0;
        double price = purchasePrice != null ? purchasePrice : 0.0;
        double lineGross = qty * price;

        double disc = (discountPercent != null && discountPercent > 0)
                ? lineGross * discountPercent / 100.0
                : 0.0;
        this.discountAmount = round(disc);

        double taxable = lineGross - disc;
        this.taxableAmount = round(taxable);

        double totalGstPct = gstPercent != null ? gstPercent : 0.0;
        double totalGst = taxable * totalGstPct / 100.0;
        this.gstAmount = round(totalGst);

        // Split GST based on type
        if ("IGST".equals(gstType)) {
            this.igstPercent = totalGstPct;
            this.cgstPercent = 0.0;
            this.sgstPercent = 0.0;
            this.igstAmount = round(totalGst);
            this.cgstAmount = 0.0;
            this.sgstAmount = 0.0;
        } else {
            // Default CGST + SGST (intra-state)
            this.cgstPercent = totalGstPct / 2.0;
            this.sgstPercent = totalGstPct / 2.0;
            this.igstPercent = 0.0;
            this.cgstAmount = round(totalGst / 2.0);
            this.sgstAmount = round(totalGst / 2.0);
            this.igstAmount = 0.0;
        }

        this.amount = round(taxable + totalGst);

        // Snapshot medicine name
        if (medicineName == null && medicine != null) {
            medicineName = medicine.getName();
            if (hsnCode == null)
                hsnCode = medicine.getHsnCode();
        }
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
