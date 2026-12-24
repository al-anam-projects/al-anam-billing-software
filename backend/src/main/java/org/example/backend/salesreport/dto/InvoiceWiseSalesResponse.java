package org.example.backend.salesreport.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InvoiceWiseSalesResponse(
        Long invoiceId,
        String invoiceNumber,
        LocalDate invoiceDate,
        String customerName,
        String customerPhone,
        BigDecimal grossTotal,
        BigDecimal returnAmount,
        BigDecimal adjustedTotal,
        BigDecimal totalPaid,
        BigDecimal balanceDue,
        String paymentStatus,
        String invoiceStatus
) {}