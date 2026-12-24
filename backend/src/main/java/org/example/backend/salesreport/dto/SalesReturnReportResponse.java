package org.example.backend.salesreport.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalesReturnReportResponse(
        Long returnId,
        String returnNumber,
        LocalDate returnDate,
        String invoiceNumber,
        String customerName,
        String productName,
        BigDecimal returnQuantity,
        BigDecimal returnUnitPrice,
        BigDecimal returnAmount
) {}