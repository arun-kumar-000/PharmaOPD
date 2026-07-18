package com.pharma.opd.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@Table(name = "opd_entries")
public class OpdEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;

    private String tempPatientName; // Fallback if patient is not registered
    private String alternateMobile; // Secondary contact
    private String uhid; // Derived from patient or generated for internal tracking

    @ManyToOne
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    private Double consultationFees;
    private Double medicineTotal = 0.0;
    private Double grandTotal = 0.0;
    private Double paidAmount = 0.0;
    private Double balanceAmount = 0.0;

    private String paymentMode; // CASH, UPI, CARD
    private String status; // ACTIVE, CANCELLED
    private String billingStatus; // UNPAID, PARTIAL, PAID

    private String remarks;
    private String tests;
    private String prescriptionNotes;
    private String followUp;

    private Double discountAmount = 0.0; // Final bill level discount

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "opd_entry_id")
    private List<OpdMedicineItem> medicines = new ArrayList<>();

    private LocalDateTime visitDate;
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (visitDate == null)
            visitDate = LocalDateTime.now();
        calculateTotals();
    }

    public void calculateTotals() {
        this.medicineTotal = medicines.stream().mapToDouble(i -> i.getTotalPrice() != null ? i.getTotalPrice() : 0.0)
                .sum();
        double rawTotal = (consultationFees != null ? consultationFees : 0.0) + this.medicineTotal;
        double discount = (discountAmount != null ? discountAmount : 0.0);
        this.grandTotal = Math.max(0, rawTotal - discount);
        this.balanceAmount = this.grandTotal - (paidAmount != null ? paidAmount : 0.0);
    }
}
