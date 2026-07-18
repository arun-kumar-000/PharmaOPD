package com.pharma.opd.model;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Entity
@Data
@Table(name = "medicines")
public class Medicine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identity
    private String name;
    private String genericName;
    private String brandName;
    private String manufacturer;
    private String category;
    private String saltComposition;
    private String hsnCode;
    private String barcode;
    private String unitType;
    private String packingSize;

    // Pricing
    private Double purchasePrice;
    private Double salePrice;
    private Double mrp;
    private Double gstPercentage;
    private Double discountPercentage;

    // Stock
    private Integer currentStock;
    private Integer minStock;
    private Integer maxStock;

    // Batch & Expiry
    private String batchNumber;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate expiryDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate manufacturingDate;

    // Location
    private String rackLocation;
    private String storageLocation;

    // Supplier
    private String supplierName;
    private String imagePath;
    private boolean deleted = false;
    private java.time.LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = java.time.LocalDateTime.now();
    }
}
