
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

    private String returnNumber;

    private Long salesInvoiceId;

    private String invoiceNumber;

    private String customerName;

    private LocalDate returnDate;

    private String returnReason;

    private String returnDescription;


    // RETURN TOTALS

    private BigDecimal totalReturnAmount;

    private BigDecimal totalTaxableAmount;


    // INVOICE-LEVEL GST REVERSAL

    private BigDecimal cgstAmount;

    private BigDecimal sgstAmount;

    private BigDecimal igstAmount;

    private BigDecimal totalTaxAmount;


    // REFUND AMOUNT

    private BigDecimal refundAmount;


    // REFUND DETAILS

    private String refundMethod;

    private String refundReference;


    // STATUS

    private String returnStatus;


    // NOTES

    private String notes;


    // RETURNED PRODUCTS

    private List<SalesReturnItemResponse> items;


    // TIMESTAMPS

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
