package com.pharma.opd.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@Table(name = "purchase_bills")
public class PurchaseBill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Bill Type
    private String type; // INVOICE, PURCHASE_ORDER, CREDIT_NOTE, RETURN

    // Internal tracking
    private String invoiceNumber; // Auto generated internal ref
    private String purchaseOrderNumber; // PO number for PO type

    // Supplier Invoice Details
    private String supplierInvoiceNumber;
    private LocalDate invoiceDate;
    private LocalDate purchaseDate;

    @ManyToOne
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    // GST Type: determined by supplier state vs company state
    // "CGST_SGST" = intra-state, "IGST" = inter-state
    private String gstType = "CGST_SGST";
    private String supplierState; // Captured from supplier at time of bill

    // Totals — CGST+SGST or IGST
    private Double totalCgstAmount = 0.0;
    private Double totalSgstAmount = 0.0;
    private Double totalIgstAmount = 0.0;

    // Credit Terms
    private Integer creditDays;
    private LocalDate dueDate; // Auto calculated from invoiceDate + creditDays

    // Reference (for Credit Note / Return – links back to original bill)
    private Long referenceInvoiceId;
    private String referenceInvoiceNumber;
    private String returnReason;

    // Financial Totals
    private Double subtotal; // Sum of taxable items before GST
    private Double totalGstAmount; // Total GST (all types)
    private Double totalDiscountAmount;
    private Double transportCharges;
    private Double otherCharges;
    private Double roundOff;
    private Double netAmount;
    private Double paidAmount;
    private Double dueAmount;

    // Payment
    private String paymentMode; // CASH, CHEQUE, BANK_TRANSFER, CREDIT, UPI
    private String chequeNumber;
    private String bankName;
    private String transactionRef;
    private String status; // PENDING, PARTIAL, PAID

    // Notes
    private String remarks;
    private String invoiceImagePath;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "purchaseBill", orphanRemoval = true)
    private List<PurchaseBillItem> items = new ArrayList<>();

    private LocalDateTime createdAt;
    private boolean deleted = false;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (type == null)
            type = "INVOICE";
        if (purchaseDate == null)
            purchaseDate = LocalDate.now();
    }

    // ── Determine GST type based on states ───────────────────────────────────
    public void resolveGstType(String companyState) {
        if (supplier != null && supplier.getState() != null && companyState != null) {
            boolean sameState = supplier.getState().trim()
                    .equalsIgnoreCase(companyState.trim());
            this.gstType = sameState ? "CGST_SGST" : "IGST";
            this.supplierState = supplier.getState();
        } else {
            this.gstType = "CGST_SGST"; // default
        }
        // Propagate gstType to all items
        if (items != null) {
            items.forEach(i -> i.setGstType(this.gstType));
        }
    }

    // ── Recalculate all totals from items ────────────────────────────────────
    public void calculateTotals() {
        double sub = 0, gst = 0, disc = 0, cgst = 0, sgst = 0, igst = 0;
        if (items != null) {
            for (PurchaseBillItem item : items) {
                item.setGstType(this.gstType != null ? this.gstType : "CGST_SGST");
                item.calculateAmounts();
                sub += item.getTaxableAmount() != null ? item.getTaxableAmount() : 0;
                gst += item.getGstAmount() != null ? item.getGstAmount() : 0;
                disc += item.getDiscountAmount() != null ? item.getDiscountAmount() : 0;
                cgst += item.getCgstAmount() != null ? item.getCgstAmount() : 0;
                sgst += item.getSgstAmount() != null ? item.getSgstAmount() : 0;
                igst += item.getIgstAmount() != null ? item.getIgstAmount() : 0;
            }
        }
        this.subtotal = round(sub);
        this.totalGstAmount = round(gst);
        this.totalDiscountAmount = round(disc);
        this.totalCgstAmount = round(cgst);
        this.totalSgstAmount = round(sgst);
        this.totalIgstAmount = round(igst);

        double net = sub + gst
                + (transportCharges != null ? transportCharges : 0)
                + (otherCharges != null ? otherCharges : 0)
                + (roundOff != null ? roundOff : 0);
        this.netAmount = round(net);
        this.dueAmount = round(netAmount - (paidAmount != null ? paidAmount : 0));

        if (dueAmount <= 0)
            status = "PAID";
        else if (paidAmount != null && paidAmount > 0)
            status = "PARTIAL";
        else
            status = "PENDING";
    }

    private double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
