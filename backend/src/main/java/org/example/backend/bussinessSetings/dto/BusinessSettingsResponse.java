
package org.example.backend.bussinessSetings.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class BusinessSettingsResponse {

    private Long id;

    // Business Details

    private String businessName;
    private String businessType;
    private String businessAddress;
    private String city;
    private String district;
    private String state;
    private String stateCode;
    private String pincode;

    // Contact Details

    private String phoneNumber;
    private String alternatePhoneNumber;
    private String email;

    // GST Details

    private String gstNumber;
    private String gstRegistrationType;

    // Logo Details

    private String logoUrl;

    // Bank Details

    private String bankName;
    private String accountHolderName;
    private String accountNumber;
    private String ifscCode;
    private String branchName;
    private String upiId;

    // Invoice Details

    private String invoiceNotes;
    private String termsAndConditions;
    private String authorizedPersonName;

    // Status

    private Boolean status;

    // Timestamps

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
