package com.pharma.opd.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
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
    @JoinColumn(name = "patient_id")
    private Patient patient;

    private String patientName; // Snapshot for fast display
    private String doctorName;

    // GST info
    private String gstType = "CGST_SGST"; // CGST_SGST or IGST
    private Double totalTaxableAmount = 0.0;
    private Double totalGstAmount = 0.0;
    private Double totalCgstAmount = 0.0;
    private Double totalSgstAmount = 0.0;
    private Double totalIgstAmount = 0.0;
    private Double totalDiscountAmount = 0.0;
    private Double roundOff = 0.0;

    private Double netAmount = 0.0;
    private Double paidAmount = 0.0;
    private Double dueAmount = 0.0;

    private String paymentMode; // CASH, CARD, UPI, CREDIT
    private String status; // PAID, PARTIAL, DUE

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "sale", orphanRemoval = true)
    private List<SaleItem> items = new ArrayList<>();

    private boolean deleted = false;
    private String createdBy;

    @PrePersist
    protected void onCreate() {
        if (saleDate == null)
            saleDate = LocalDateTime.now();
        calculateTotals();
    }

    public void calculateTotals() {
        double sub = 0, gst = 0, disc = 0, cgst = 0, sgst = 0, igst = 0;
        if (items != null) {
            for (SaleItem item : items) {
                item.setSale(this);
                item.calculateAmounts(this.gstType);
                sub += item.getTaxableAmount() != null ? item.getTaxableAmount() : 0;
                gst += item.getGstAmount() != null ? item.getGstAmount() : 0;
                disc += item.getDiscountAmount() != null ? item.getDiscountAmount() : 0;
                cgst += item.getCgstAmount() != null ? item.getCgstAmount() : 0;
                sgst += item.getSgstAmount() != null ? item.getSgstAmount() : 0;
                igst += item.getIgstAmount() != null ? item.getIgstAmount() : 0;
            }
        }
        this.totalTaxableAmount = round(sub);
        this.totalGstAmount = round(gst);
        this.totalDiscountAmount = round(disc);
        this.totalCgstAmount = round(cgst);
        this.totalSgstAmount = round(sgst);
        this.totalIgstAmount = round(igst);

        double total = sub + gst + (roundOff != null ? roundOff : 0);
        this.netAmount = round(total);
        this.dueAmount = round(this.netAmount - (paidAmount != null ? paidAmount : 0));

        if (this.dueAmount <= 0)
            this.status = "PAID";
        else if (this.paidAmount > 0)
            this.status = "PARTIAL";
        else
            this.status = "DUE";
    }

    private double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
