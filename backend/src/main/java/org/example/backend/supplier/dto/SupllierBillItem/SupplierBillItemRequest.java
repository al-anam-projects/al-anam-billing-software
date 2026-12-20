
package org.example.backend.supplier.dto.SupllierBillItem;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SupplierBillItemRequest {

    // Supplier's product name from the invoice
    @NotBlank(message = "Supplier product name is required")
    @Size(max = 255)
    private String supplierProductName;

    // Purchased quantity
    @NotNull(message = "Quantity is required")
    @DecimalMin(value = "0.01", message = "Quantity must be greater than zero")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal quantity;

    // Purchase price per unit
    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.00", message = "Unit price cannot be negative")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal unitPrice;

    // GST percentage
    @DecimalMin(value = "0.00", message = "GST cannot be negative")
    @DecimalMax(value = "100.00", message = "GST cannot exceed 100%")
    @Digits(integer = 3, fraction = 2)
    private BigDecimal gstPercentage;
}
