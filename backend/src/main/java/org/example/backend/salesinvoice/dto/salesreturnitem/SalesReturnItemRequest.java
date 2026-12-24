
package org.example.backend.salesinvoice.dto.salesreturnitem;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class SalesReturnItemRequest {

    // Original invoice item
    @NotNull(message = "Invoice item ID is required")
    @Positive(message = "Invalid invoice item ID")
    private Long salesInvoiceItemId;

    // Quantity being returned
    @NotNull(message = "Return quantity is required")
    @DecimalMin(
            value = "0.001",
            message = "Return quantity must be greater than zero"
    )
    @Digits(
            integer = 9,
            fraction = 3,
            message = "Return quantity supports up to 3 decimal places"
    )
    private BigDecimal returnQuantity;

    // Actual unit price accepted for this return
    @NotNull(message = "Return unit price is required")
    @DecimalMin(
            value = "0.00",
            message = "Return unit price cannot be negative"
    )
    @Digits(
            integer = 10,
            fraction = 2,
            message = "Return unit price supports up to 2 decimal places"
    )
    private BigDecimal returnUnitPrice;

    // GOOD / DAMAGED / DEFECTIVE
    @Size(
            max = 30,
            message = "Item condition cannot exceed 30 characters"
    )
    private String itemCondition;

    @Size(
            max = 300,
            message = "Notes cannot exceed 300 characters"
    )
    private String notes;
}
