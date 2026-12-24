package org.example.backend.salesreport.dto;

import java.math.BigDecimal;

public record CategoryWiseSalesResponse(
        Long categoryId,
        String categoryName,
        Long totalProducts,
        BigDecimal quantitySold,
        BigDecimal grossSales,
        BigDecimal returnAmount,
        BigDecimal netSales
) {}