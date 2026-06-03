package com.pharma.opd.model;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "patients")
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String uhid;

    // Basic Info
    private String name;
    private String fatherOrHusbandName;
    private String gender;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateOfBirth;

    private Integer age;
    private String bloodGroup;
    private String maritalStatus;
    private String occupation;
    private String photoPath;

    // Contact
    private String mobile;
    private String alternateMobile;
    private String email;

    // Address
    private String address;
    private String city;
    private String state;
    private String pincode;

    // Clinical
    private Double weight;
    private Double height;
    private String bp;
    private String sugarLevel;
    private String allergyDetails;

    // ID Docs
    private String aadhaarNumber;
    private String panNumber;

    // Referral
    private String referredBy;
    private String emergencyContact;
    private String emergencyContactName;

    private boolean deleted = false;
    private LocalDateTime registrationDate;

    @PrePersist
    protected void onCreate() {
        registrationDate = LocalDateTime.now();
    }
}
