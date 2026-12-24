
package org.example.backend.salesinvoice.dto.salesreturn;

import lombok.Getter;
import lombok.Setter;

import org.example.backend.salesinvoice.dto.salesreturnitem.SalesReturnItemResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class SalesReturnResponse {

    private Long id;

    // Return document information
    private String returnNumber;
    private LocalDate returnDate;
    private String returnStatus;

    // Original invoice information
    private Long salesInvoiceId;
    private String invoiceNumber;
    private LocalDate invoiceDate;

    // Customer information
    private String customerName;

    // Return description
    private String returnReason;
    private String returnDescription;
    private String notes;

    // Returned product totals
    private BigDecimal totalTaxableAmount;

    // GST amounts
    private BigDecimal cgstAmount;
    private BigDecimal sgstAmount;
    private BigDecimal igstAmount;
    private BigDecimal totalTaxAmount;

    // Final return document amount including GST
    private BigDecimal totalReturnAmount;

    // Returned product details
    private List<SalesReturnItemResponse> items;

    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
