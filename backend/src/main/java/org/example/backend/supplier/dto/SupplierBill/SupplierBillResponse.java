
package org.example.backend.supplier.dto.SupplierBill;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import org.example.backend.supplier.entity.SupplierPaymentMethod;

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

    // Payment details
    private LocalDate paymentDate;

    private SupplierPaymentMethod transactionType;

    private String transactionReference;

    // Supplier invoice attachment
    private String billImageUrl;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
