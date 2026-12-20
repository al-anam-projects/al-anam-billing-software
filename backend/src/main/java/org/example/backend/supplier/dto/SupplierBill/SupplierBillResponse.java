
package org.example.backend.supplier.dto.SupplierBill;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SupplierBillResponse {

    private Long id;

    private Long supplierId;

    private String supplierName;

    private String supplierInvoiceNumber;

    private LocalDate purchaseDate;

    private BigDecimal totalAmount;

    private String billImageUrl;

    private String billImagePublicId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
