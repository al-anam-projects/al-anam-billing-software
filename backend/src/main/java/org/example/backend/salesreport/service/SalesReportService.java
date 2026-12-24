package org.example.backend.salesreport.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.backend.salesinvoice.entity.SalesInvoice;
import org.example.backend.salesreport.dto.CategoryWiseSalesResponse;
import org.example.backend.salesreport.dto.CustomerWiseSalesResponse;
import org.example.backend.salesreport.dto.InvoiceWiseSalesResponse;
import org.example.backend.salesreport.dto.ProductWiseSalesResponse;
import org.example.backend.salesreport.dto.SalesReportSummaryResponse;
import org.example.backend.salesreport.dto.SalesReturnReportResponse;
import org.example.backend.salesreport.repo.SalesReportRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SalesReportService {

    private final SalesReportRepository salesReportRepository;

    public SalesReportService(
            SalesReportRepository salesReportRepository) {
        this.salesReportRepository = salesReportRepository;
    }

    // ==============================
    // SALES SUMMARY
    // ==============================

    public SalesReportSummaryResponse getSalesSummary(
            LocalDate startDate,
            LocalDate endDate) {

        validateDates(startDate, endDate);

        BigDecimal grossSales = decimal(
                salesReportRepository.findGrossSales(startDate, endDate)
        );

        BigDecimal totalReturns = decimal(
                salesReportRepository.findTotalSalesReturns(startDate, endDate)
        );

        BigDecimal netSales = grossSales.subtract(totalReturns);

        BigDecimal totalCollections = decimal(
                salesReportRepository.findTotalCollections(startDate, endDate)
        );

        BigDecimal outstanding = decimal(
                salesReportRepository.findTotalOutstanding(startDate, endDate)
        );

        return new SalesReportSummaryResponse(
                grossSales,
                totalReturns,
                netSales,
                totalCollections,
                outstanding
        );
    }

    // ==============================
    // PRODUCT-WISE SALES
    // ==============================

    public List<ProductWiseSalesResponse> getProductWiseSales(
            LocalDate startDate,
            LocalDate endDate) {

        validateDates(startDate, endDate);

        Map<Long, BigDecimal> returnedQuantityMap = new HashMap<>();
        Map<Long, BigDecimal> returnAmountMap = new HashMap<>();

        List<Object[]> returnRows =
                salesReportRepository.findProductWiseReturns(
                        startDate, endDate
                );

        for (Object[] row : returnRows) {

            Long productId = longValue(row[0]);

            returnedQuantityMap.put(productId, decimal(row[1]));
            returnAmountMap.put(productId, decimal(row[2]));
        }

        List<Object[]> salesRows =
                salesReportRepository.findProductWiseSales(
                        startDate, endDate
                );

        return salesRows.stream().map(row -> {

            Long productId = longValue(row[0]);

            String productName = stringValue(row[1]);
            String categoryName = stringValue(row[2]);

            BigDecimal quantitySold = decimal(row[3]);
            BigDecimal grossSales = decimal(row[4]);
            BigDecimal averageUnitPrice = decimal(row[5]);

            BigDecimal returnedQuantity =
                    returnedQuantityMap.getOrDefault(
                            productId, BigDecimal.ZERO
                    );

            BigDecimal returnAmount =
                    returnAmountMap.getOrDefault(
                            productId, BigDecimal.ZERO
                    );

            BigDecimal netSales =
                    grossSales.subtract(returnAmount);

            return new ProductWiseSalesResponse(
                    productId,
                    productName,
                    categoryName,
                    quantitySold,
                    averageUnitPrice,
                    grossSales,
                    returnedQuantity,
                    returnAmount,
                    netSales
            );

        }).toList();
    }

    // ==============================
    // CATEGORY-WISE SALES
    // ==============================

    public List<CategoryWiseSalesResponse> getCategoryWiseSales(
            LocalDate startDate,
            LocalDate endDate) {

        validateDates(startDate, endDate);

        Map<Long, BigDecimal> returnAmountMap = new HashMap<>();

        List<Object[]> returnRows =
                salesReportRepository.findCategoryWiseReturns(
                        startDate, endDate
                );

        for (Object[] row : returnRows) {

            if (row[0] == null) {
                continue;
            }

            Long categoryId = longValue(row[0]);

            returnAmountMap.put(
                    categoryId,
                    decimal(row[2])
            );
        }

        List<Object[]> salesRows =
                salesReportRepository.findCategoryWiseSales(
                        startDate, endDate
                );

        return salesRows.stream().map(row -> {

            Long categoryId = longValue(row[0]);

            String categoryName = stringValue(row[1]);

            Long totalProducts = longValue(row[2]);

            BigDecimal quantitySold = decimal(row[3]);
            BigDecimal grossSales = decimal(row[4]);

            BigDecimal returnAmount =
                    returnAmountMap.getOrDefault(
                            categoryId, BigDecimal.ZERO
                    );

            BigDecimal netSales =
                    grossSales.subtract(returnAmount);

            return new CategoryWiseSalesResponse(
                    categoryId,
                    categoryName,
                    totalProducts,
                    quantitySold,
                    grossSales,
                    returnAmount,
                    netSales
            );

        }).toList();
    }

    // ==============================
    // INVOICE-WISE SALES
    // ==============================

    public List<InvoiceWiseSalesResponse> getInvoiceWiseSales(
            LocalDate startDate,
            LocalDate endDate) {

        validateDates(startDate, endDate);

        List<SalesInvoice> invoices =
                salesReportRepository.findInvoiceWiseSales(
                        startDate, endDate
                );

        return invoices.stream().map(invoice ->

                new InvoiceWiseSalesResponse(
                        invoice.getId(),
                        invoice.getInvoiceNumber(),
                        invoice.getInvoiceDate(),
                        invoice.getCustomerName(),
                        invoice.getCustomerPhone(),
                        decimal(invoice.getGrandTotal()),
                        decimal(invoice.getTotalReturnedAmount()),
                        decimal(invoice.getAdjustedGrandTotal()),
                        decimal(invoice.getTotalPaid()),
                        decimal(invoice.getBalanceDue()),
                        invoice.getPaymentStatus(),
                        invoice.getInvoiceStatus()
                )

        ).toList();
    }

    // ==============================
    // CUSTOMER-WISE SALES
    // ==============================

    public List<CustomerWiseSalesResponse> getCustomerWiseSales(
            LocalDate startDate,
            LocalDate endDate) {

        validateDates(startDate, endDate);

        List<Object[]> rows =
                salesReportRepository.findCustomerWiseSales(
                        startDate, endDate
                );

        return rows.stream().map(row ->

                new CustomerWiseSalesResponse(
                        row[0] == null ? null : longValue(row[0]),
                        stringValue(row[1]),
                        longValue(row[2]),
                        decimal(row[3]),
                        decimal(row[4]),
                        decimal(row[5]),
                        decimal(row[6]),
                        decimal(row[7])
                )

        ).toList();
    }

    // ==============================
    // SALES RETURNS
    // ==============================

    public List<SalesReturnReportResponse> getSalesReturns(
            LocalDate startDate,
            LocalDate endDate) {

        validateDates(startDate, endDate);

        List<Object[]> rows =
                salesReportRepository.findSalesReturnDetails(
                        startDate, endDate
                );

        return rows.stream().map(row ->

                new SalesReturnReportResponse(
                        longValue(row[0]),
                        stringValue(row[1]),
                        (LocalDate) row[2],
                        stringValue(row[3]),
                        stringValue(row[4]),
                        stringValue(row[5]),
                        decimal(row[6]),
                        decimal(row[7]),
                        decimal(row[8])
                )

        ).toList();
    }

    // ==============================
    // VALIDATION
    // ==============================

    private void validateDates(
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Start date and end date are required."
            );
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date."
            );
        }
    }

    // ==============================
    // CONVERSION HELPERS
    // ==============================

    private BigDecimal decimal(Object value) {

        if (value == null) {
            return BigDecimal.ZERO;
        }

        if (value instanceof BigDecimal bigDecimal) {
            return bigDecimal;
        }

        if (value instanceof Number number) {
            return BigDecimal.valueOf(number.doubleValue());
        }

        return new BigDecimal(value.toString());
    }

    private Long longValue(Object value) {

        if (value == null) {
            return 0L;
        }

        if (value instanceof Number number) {
            return number.longValue();
        }

        return Long.valueOf(value.toString());
    }

    private String stringValue(Object value) {

        return value == null ? "" : value.toString();
    }
}