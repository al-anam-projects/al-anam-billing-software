package org.example.backend.salesreport.dto;

import java.math.BigDecimal;

public record SalesReportSummaryResponse(
        BigDecimal grossSales,
        BigDecimal totalReturns,
        BigDecimal netSales,
        BigDecimal totalCollections,
        BigDecimal outstanding
) {}