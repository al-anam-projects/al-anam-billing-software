
package org.example.backend.bussinessSetings.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BusinessSettingsRequest {

    // Business Details

    @NotBlank(message = "Business name is required")
    @Size(max = 200, message = "Business name cannot exceed 200 characters")
    private String businessName;

    @Size(max = 100)
    private String businessType;

    @Size(max = 500)
    private String businessAddress;

    @Size(max = 100)
    private String city;

    @Size(max = 100)
    private String district;

    @Size(max = 100)
    private String state;

    @Size(max = 10)
    private String stateCode;

    @Size(max = 10)
    private String pincode;


    // Contact Details

    @Size(max = 20)
    private String phoneNumber;

    @Size(max = 20)
    private String alternatePhoneNumber;

    @Email(message = "Enter a valid email address")
    @Size(max = 150)
    private String email;


    // GST Details

    @Size(max = 20)
    private String gstNumber;

    @Pattern(
            regexp = "(?i)REGULAR|COMPOSITION|UNREGISTERED",
            message = "GST registration type must be REGULAR, COMPOSITION or UNREGISTERED"
    )
    @Size(max = 30)
    private String gstRegistrationType;


    // Bank Details

    @Size(max = 150)
    private String bankName;

    @Size(max = 150)
    private String accountHolderName;

    @Size(max = 50)
    private String accountNumber;

    @Size(max = 20)
    private String ifscCode;

    @Size(max = 100)
    private String branchName;

    @Size(max = 150)
    private String upiId;


    // Invoice Details

    @Size(max = 500)
    private String invoiceNotes;

    @Size(max = 1000)
    private String termsAndConditions;

    @Size(max = 100)
    private String authorizedPersonName;

}
