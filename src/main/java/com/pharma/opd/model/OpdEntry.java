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
        this.medicineTotal = medicines.stream().mapToDouble(OpdMedicineItem::getTotalPrice).sum();
        this.grandTotal = (consultationFees != null ? consultationFees : 0.0) + this.medicineTotal;
        this.balanceAmount = this.grandTotal - (paidAmount != null ? paidAmount : 0.0);
    }
}
