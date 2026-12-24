package org.example.backend.paymentreport.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentSummaryResponse {

    // Invoice totals
    private BigDecimal totalInvoice;
    private BigDecimal totalReturnAmount;
    private BigDecimal netInvoiceAmount;

    // Payment breakdown
    private BigDecimal totalInitialPayment;
    private BigDecimal totalAdditionalPayment;
    private BigDecimal totalReceived;

    // Outstanding
    private BigDecimal totalOutstanding;

    // Counts
    private Long totalPayments;
    private Long totalInvoices;
    private Long paidInvoices;
    private Long partiallyPaidInvoices;
    private Long unpaidInvoices;
}