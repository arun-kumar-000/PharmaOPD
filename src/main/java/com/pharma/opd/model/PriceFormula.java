package com.pharma.opd.model;

import jakarta.persistence.*;

@Entity
@Table(name = "price_formulas")
public class PriceFormula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** User-friendly label, e.g. "Purchase +20%" */
    private String name;

    /** Base field: PURCHASE_PRICE or MRP */
    @Column(nullable = false)
    private String baseField = "PURCHASE_PRICE"; // PURCHASE_PRICE | MRP

    /** Operation: ADD or SUBTRACT */
    @Column(nullable = false)
    private String operation = "ADD"; // ADD | SUBTRACT

    /** Percentage to add/subtract */
    @Column(nullable = false)
    private Double percentage = 0.0;

    /** If true, this formula is used as the default for new rows */
    private boolean defaultFormula = false;

    /** Soft delete */
    private boolean deleted = false;

    // ── Computed helper ──────────────────────────────────────────────────────
    /**
     * Calculate sale price from base value using this formula.
     * base = purchasePrice or mrp depending on baseField.
     */
    public double compute(double purchasePrice, double mrp) {
        double base = "MRP".equals(baseField) ? mrp : purchasePrice;
        double factor = percentage / 100.0;
        if ("SUBTRACT".equals(operation)) {
            return Math.max(0, base - base * factor);
        } else {
            return base + base * factor;
        }
    }

    /** Human-readable description for UI */
    public String describe() {
        String base = "MRP".equals(baseField) ? "MRP" : "Purchase";
        String op = "SUBTRACT".equals(operation) ? " - " : " + ";
        return base + op + percentage + "%";
    }

    // ── Getters & Setters ────────────────────────────────────────────────────
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBaseField() {
        return baseField;
    }

    public void setBaseField(String baseField) {
        this.baseField = baseField;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public Double getPercentage() {
        return percentage;
    }

    public void setPercentage(Double percentage) {
        this.percentage = percentage;
    }

    public boolean isDefaultFormula() {
        return defaultFormula;
    }

    public void setDefaultFormula(boolean defaultFormula) {
        this.defaultFormula = defaultFormula;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }
}
