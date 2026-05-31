package com.pharma.opd.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "prescription_items")
public class PrescriptionItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "prescription_id")
    private Prescription prescription;

    private String medicineName;
    private String dosage;
    private String frequency; // 1-0-1, 1-1-1, etc.
    private String duration;
    private String mealInstruction; // Before/After food
    private boolean morning;
    private boolean afternoon;
    private boolean evening;
    private boolean night;
    private String notes;
}
