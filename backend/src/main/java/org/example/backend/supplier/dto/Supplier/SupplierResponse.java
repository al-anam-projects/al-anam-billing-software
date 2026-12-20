package org.example.backend.supplier.dto.Supplier;

import org.example.backend.supplier.entity.SupplierStatus;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SupplierResponse {

    private Long id;

    private String supplierName;

    private String contactPerson;

    private String phoneNumber;

    private String alternatePhoneNumber;

    private String email;

    private String address;

    private String city;

    private String district;

    private String state;

    private String pincode;

    private String gstNumber;

    private SupplierStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
