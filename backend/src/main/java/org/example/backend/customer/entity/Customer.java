
package org.example.backend.customer.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "customers",
        indexes = {
                @Index(name = "idx_customer_shop_name", columnList = "shop_name"),
                @Index(name = "idx_customer_phone", columnList = "phone_number"),
                @Index(name = "idx_customer_type", columnList = "customer_type"),
                @Index(name = "idx_customer_status", columnList = "status"),
                @Index(name = "idx_customer_gst_number", columnList = "gst_number")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // CUSTOMER TYPE
    @Enumerated(EnumType.STRING)
    @Column(name = "customer_type", nullable = false, length = 20)
    private CustomerType customerType;

    // SHOP DETAILS
    @Column(name = "shop_name", nullable = false, length = 150)
    private String shopName;

    @Column(name = "owner_name", length = 150)
    private String ownerName;

    // CONTACT DETAILS
    @Column(name = "phone_number", nullable = false, length = 15)
    private String phoneNumber;

    @Column(name = "alternate_phone_number", length = 15)
    private String alternatePhoneNumber;

    // ADDRESS
    @Column(length = 255)
    private String address;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String district;

    @Column(length = 100)
    private String state;

    @Column(length = 10)
    private String pincode;

    // GST DETAILS
    @Column(name = "gst_number", length = 15)
    private String gstNumber;

    @Column(name = "gst_state_code", length = 2)
    private String gstStateCode;

    // STATUS
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CustomerStatus status = CustomerStatus.ACTIVE;

    // TIMESTAMPS
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // EXTRACT GST STATE CODE AUTOMATICALLY
    @PrePersist
    @PreUpdate
    public void extractGstStateCode() {

        if (gstNumber != null && !gstNumber.isBlank()) {

            String cleanedGst = gstNumber.trim().toUpperCase();

            this.gstNumber = cleanedGst;

            if (cleanedGst.length() == 15) {
                this.gstStateCode = cleanedGst.substring(0, 2);
            } else {
                this.gstStateCode = null;
            }

        } else {
            this.gstNumber = null;
            this.gstStateCode = null;
        }
    }
}
