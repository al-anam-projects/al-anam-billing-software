package org.example.backend.paymentreport.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerWisePaymentResponse {

    private Long customerId;
    private String customerName;

    // Invoice totals
    private BigDecimal totalInvoice;
    private BigDecimal totalReturnAmount;
    private BigDecimal netInvoiceAmount;

    // Payment breakdown
    private BigDecimal totalInitialPayment;
    private BigDecimal totalAdditionalPayment;

    // Collection and outstanding
    private BigDecimal totalReceived;
    private BigDecimal outstanding;

    // Counts
    private Long totalInvoices;
    private Long totalPayments;

    private Long paidInvoices;
    private Long partiallyPaidInvoices;
    private Long unpaidInvoices;
}