
package org.example.backend.salesinvoice.dto.salesreturn;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

import org.example.backend.salesinvoice.dto.salesreturnitem.SalesReturnItemRequest;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class SalesReturnRequest {

    // Original invoice number
    @NotBlank(message = "Invoice number is required")
    @Size(
            max = 30,
            message = "Invoice number cannot exceed 30 characters"
    )
    private String invoiceNumber;

    // Date on which products are returned
    @NotNull(message = "Return date is required")
    private LocalDate returnDate;

    // Reason for returning products
    @NotBlank(message = "Return reason is required")
    @Size(
            max = 50,
            message = "Return reason cannot exceed 50 characters"
    )
    private String returnReason;

    // Additional return description
    @Size(
            max = 500,
            message = "Return description cannot exceed 500 characters"
    )
    private String returnDescription;

    // Additional notes
    @Size(
            max = 500,
            message = "Notes cannot exceed 500 characters"
    )
    private String notes;

    // Returned products
    @NotEmpty(message = "At least one returned product is required")
    @Valid
    private List<SalesReturnItemRequest> items;
}
