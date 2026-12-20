
package org.example.backend.supplier.dto.SupplierBill;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SupplierBillRequest {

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
    @DecimalMin(value = "0.01")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal totalAmount;

    // Uploaded supplier invoice image or PDF
    private MultipartFile billFile;
}
