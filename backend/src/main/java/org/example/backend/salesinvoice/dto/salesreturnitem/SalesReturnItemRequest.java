
package org.example.backend.salesinvoice.dto.salesreturnitem;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class SalesReturnItemRequest {

    @NotNull(message = "Invoice item ID is required")
    @Positive(message = "Invalid invoice item ID")
    private Long salesInvoiceItemId;

    @NotNull(message = "Return quantity is required")
    @DecimalMin(
            value = "0.001",
            message = "Return quantity must be greater than zero"
    )
    private BigDecimal returnQuantity;

    private String itemCondition;

    // GOOD / DAMAGED / DEFECTIVE

    private String notes;
}
