package org.example.backend.customer.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import org.example.backend.customer.entity.CustomerType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerUpdateRequest {

    @NotNull(message = "Customer type is required")
    private CustomerType customerType;

    @NotBlank(message = "Shop or customer name is required")
    @Size(max = 150)
    private String shopName;

    @Size(max = 150)
    private String ownerName;

    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "^[0-9]{10,15}$",
            message = "Phone number must contain 10 to 15 digits"
    )
    private String phoneNumber;

    @Pattern(
            regexp = "^[0-9]{10,15}$",
            message = "Alternate phone number must contain 10 to 15 digits"
    )
    private String alternatePhoneNumber;

    @Size(max = 255)
    private String address;

    @Size(max = 100)
    private String city;

    @Size(max = 100)
    private String district;

    @Size(max = 100)
    private String state;

    @Pattern(
            regexp = "^[0-9]{6}$",
            message = "Pincode must contain 6 digits"
    )
    private String pincode;

    @Size(max = 20)
    private String gstNumber;
}