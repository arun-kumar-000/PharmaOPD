package com.pharma.opd.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "doctors")
public class Doctor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String specialization;
    private String qualification;
    private String registrationNumber;
    private String mobile;
    private String email;
    private Double consultationFees;
    private String opdTiming;
    private String availableDays;
    private String signaturePath;
    private boolean active = true;
}
