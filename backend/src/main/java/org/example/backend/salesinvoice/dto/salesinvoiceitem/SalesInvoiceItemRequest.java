
package org.example.backend.salesinvoice.dto.salesinvoiceitem;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class SalesInvoiceItemRequest {

    @NotNull(message = "Product ID is required")
    @Positive(message = "Invalid product ID")
    private Long productId;

    @NotNull(message = "Quantity is required")
    @DecimalMin(
            value = "0.001",
            message = "Quantity must be greater than zero"
    )
    private BigDecimal quantity;

    @NotNull(message = "Discount amount is required")
    @DecimalMin(
            value = "0.00",
            message = "Discount cannot be negative"
    )
    private BigDecimal discountAmount = BigDecimal.ZERO;
}
