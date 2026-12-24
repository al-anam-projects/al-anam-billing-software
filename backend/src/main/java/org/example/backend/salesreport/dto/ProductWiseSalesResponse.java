package org.example.backend.salesreport.dto;

import java.math.BigDecimal;

public record ProductWiseSalesResponse(
        Long productId,
        String productName,
        String categoryName,
        BigDecimal quantitySold,
        BigDecimal averageUnitPrice,
        BigDecimal grossSales,
        BigDecimal returnedQuantity,
        BigDecimal returnAmount,
        BigDecimal netSales
) {}