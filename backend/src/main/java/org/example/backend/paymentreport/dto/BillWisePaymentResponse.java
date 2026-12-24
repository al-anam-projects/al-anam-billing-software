package org.example.backend.paymentreport.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillWisePaymentResponse {

    private Long invoiceId;
    private String invoiceNumber;
    private LocalDate invoiceDate;

    private Long customerId;
    private String customerName;

    // Invoice amounts
    private BigDecimal invoiceAmount;
    private BigDecimal returnAmount;
    private BigDecimal netAmount;

    // Payment breakdown
    private BigDecimal initialPayment;
    private BigDecimal additionalPayments;

    // Payment totals
    private BigDecimal paidAmount;
    private BigDecimal balanceAmount;

    private String paymentStatus;
}