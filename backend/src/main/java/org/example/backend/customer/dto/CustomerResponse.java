package org.example.backend.customer.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import org.example.backend.customer.entity.CustomerType;
import org.example.backend.customer.entity.CustomerStatus;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponse {

    private Long id;

    private CustomerType customerType;

    private String shopName;

    private String ownerName;

    private String phoneNumber;

    private String alternatePhoneNumber;

    private String address;

    private String city;

    private String district;

    private String state;

    private String pincode;

    private String gstNumber;

    private CustomerStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}