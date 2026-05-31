package com.pharma.opd.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Data
@Table(name = "app_users")
public class AppUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    private String fullName;
    private String email;
    private String mobile;
    private String profileImage;

    private boolean enabled = true;
    private boolean accountNonLocked = true;

    @Enumerated(EnumType.STRING)
    private UserRole role;

    private LocalDateTime lastLogin;
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum UserRole {
        ADMIN, DOCTOR, PHARMACIST, RECEPTIONIST, ACCOUNTANT, LAB_TECHNICIAN
    }
}
