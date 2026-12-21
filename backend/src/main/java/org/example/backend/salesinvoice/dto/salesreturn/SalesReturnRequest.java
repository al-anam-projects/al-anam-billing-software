
package org.example.backend.salesinvoice.dto.salesreturn;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import lombok.Getter;
import lombok.Setter;

import org.example.backend.salesinvoice.dto.salesreturnitem.SalesReturnItemRequest;

import java.util.List;

@Getter
@Setter
public class SalesReturnRequest {

    @NotBlank(message = "Invoice number is required")
    private String invoiceNumber;

    @NotBlank(message = "Return reason is required")
    private String returnReason;

    private String returnDescription;

    private String refundMethod;

    // CASH / UPI / BANK_TRANSFER / CREDIT_NOTE / REPLACEMENT

    private String refundReference;

    private String notes;

    @NotEmpty(message = "At least one returned product is required")
    @Valid
    private List<SalesReturnItemRequest> items;
}
