
package org.example.backend.bussinessSetings.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "business_settings",
        indexes = {
                @Index(name = "idx_business_settings_status", columnList = "status")
        }
)
@Getter
@Setter
public class BusinessSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Business Details

    @Column(nullable = false, length = 200)
    private String businessName;

    @Column(length = 100)
    private String businessType;

    @Column(length = 500)
    private String businessAddress;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String district;

    @Column(length = 100)
    private String state;

    @Column(length = 10)
    private String stateCode;

    @Column(length = 10)
    private String pincode;

    // Contact Details

    @Column(length = 20)
    private String phoneNumber;

    @Column(length = 20)
    private String alternatePhoneNumber;

    @Column(length = 150)
    private String email;

    // GST Details

    @Column(length = 20)
    private String gstNumber;

    @Column(length = 30)
    private String gstRegistrationType;

    // Logo Details

    @Column(length = 1000)
    private String logoUrl;

    @Column(length = 500)
    private String logoPublicId;

    // Bank Details

    @Column(length = 150)
    private String bankName;

    @Column(length = 150)
    private String accountHolderName;

    @Column(length = 50)
    private String accountNumber;

    @Column(length = 20)
    private String ifscCode;

    @Column(length = 100)
    private String branchName;

    @Column(length = 150)
    private String upiId;

    // Invoice Details

    @Column(length = 500)
    private String invoiceNotes;

    @Column(length = 1000)
    private String termsAndConditions;

    @Column(length = 100)
    private String authorizedPersonName;

    // Status

    @Column(nullable = false)
    private Boolean status = true;

    // Timestamps

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
