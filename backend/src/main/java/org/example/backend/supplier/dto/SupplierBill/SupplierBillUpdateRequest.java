
package org.example.backend.supplier.dto.SupplierBill;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

import org.example.backend.supplier.entity.SupplierPaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class SupplierBillUpdateRequest {

    @NotNull(message = "Supplier ID is required")
    @Positive(message = "Invalid supplier ID")
    private Long supplierId;

    @NotBlank(message = "Supplier invoice number is required")
    @Size(max = 100)
    private String supplierInvoiceNumber;

    @NotNull(message = "Purchase date is required")
    @PastOrPresent(message = "Purchase date cannot be in the future")
    private LocalDate purchaseDate;

    @NotNull(message = "Total amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal totalAmount;

    // Date on which supplier was paid
    @NotNull(message = "Payment date is required")
    @PastOrPresent(message = "Payment date cannot be in the future")
    private LocalDate paymentDate;

    // Payment transaction type
    @NotNull(message = "Payment method is required")
    private SupplierPaymentMethod transactionType;

    // Optional transaction reference
    @Size(max = 150)
    private String transactionReference;
}
