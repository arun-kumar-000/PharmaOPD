package com.pharma.opd.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "suppliers")
public class Supplier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String gstNumber;
    private String drugLicenseNumber;
    private String mobile;
    private String email;
    private String address;
    private String city;
    private String state;

    // Bank Details
    private String bankName;
    private String accountNumber;
    private String ifscCode;

    private Double openingBalance;
    private Double runningBalance;

    private boolean active = true;
    private boolean deleted = false;
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
