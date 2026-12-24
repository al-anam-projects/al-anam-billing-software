package org.example.backend.salesreport.dto;

import java.math.BigDecimal;

public record CustomerWiseSalesResponse(
        Long customerId,
        String customerName,
        Long invoiceCount,
        BigDecimal grossSales,
        BigDecimal returnAmount,
        BigDecimal netSales,
        BigDecimal totalPaid,
        BigDecimal outstanding
) {}