package org.example.backend.salesreport.repo;

import java.time.LocalDate;
import java.util.List;

import org.example.backend.salesinvoice.entity.SalesInvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SalesReportRepository
        extends JpaRepository<SalesInvoice, Long> {

    // PRODUCT-WISE SALES
    @Query("""
        SELECT
            p.id,
            COALESCE(si.productName, p.productName),
            COALESCE(c.categoryName, 'Uncategorized'),
            COALESCE(SUM(si.quantity), 0),
            COALESCE(SUM(si.lineTotal), 0),
            COALESCE(AVG(si.unitPrice), 0)
        FROM SalesInvoiceItem si
        JOIN si.salesInvoice inv
        JOIN si.product p
        LEFT JOIN p.category c
        WHERE inv.invoiceDate BETWEEN :startDate AND :endDate
          AND inv.invoiceStatus NOT IN ('DRAFT', 'CANCELLED')
        GROUP BY p.id, si.productName, p.productName, c.categoryName
        ORDER BY p.productName
        """)
    List<Object[]> findProductWiseSales(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // PRODUCT-WISE SALES RETURNS
    @Query("""
        SELECT
            sri.salesInvoiceItem.product.id,
            COALESCE(SUM(sri.returnQuantity), 0),
            COALESCE(SUM(sri.returnTotal), 0)
        FROM SalesReturnItem sri
        JOIN sri.salesReturn sr
        WHERE sr.returnDate BETWEEN :startDate AND :endDate
          AND sr.returnStatus = 'RETURNED'
        GROUP BY sri.salesInvoiceItem.product.id
        """)
    List<Object[]> findProductWiseReturns(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // CATEGORY-WISE SALES
    @Query("""
        SELECT
            c.id,
            c.categoryName,
            COUNT(DISTINCT p.id),
            COALESCE(SUM(si.quantity), 0),
            COALESCE(SUM(si.lineTotal), 0)
        FROM SalesInvoiceItem si
        JOIN si.salesInvoice inv
        JOIN si.product p
        LEFT JOIN p.category c
        WHERE inv.invoiceDate BETWEEN :startDate AND :endDate
          AND inv.invoiceStatus NOT IN ('DRAFT', 'CANCELLED')
        GROUP BY c.id, c.categoryName
        ORDER BY c.categoryName
        """)
    List<Object[]> findCategoryWiseSales(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // CATEGORY-WISE RETURNS
    @Query("""
        SELECT
            sri.salesInvoiceItem.product.category.id,
            COALESCE(SUM(sri.returnQuantity), 0),
            COALESCE(SUM(sri.returnTotal), 0)
        FROM SalesReturnItem sri
        JOIN sri.salesReturn sr
        WHERE sr.returnDate BETWEEN :startDate AND :endDate
          AND sr.returnStatus = 'RETURNED'
        GROUP BY sri.salesInvoiceItem.product.category.id
        """)
    List<Object[]> findCategoryWiseReturns(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // CUSTOMER-WISE SALES
    @Query("""
        SELECT
            inv.customer.id,
            COALESCE(inv.customerName, 'Walk-in Customer'),
            COUNT(inv.id),
            COALESCE(SUM(inv.grandTotal), 0),
            COALESCE(SUM(inv.totalReturnedAmount), 0),
            COALESCE(SUM(inv.adjustedGrandTotal), 0),
            COALESCE(SUM(inv.totalPaid), 0),
            COALESCE(SUM(inv.balanceDue), 0)
        FROM SalesInvoice inv
        WHERE inv.invoiceDate BETWEEN :startDate AND :endDate
          AND inv.invoiceStatus NOT IN ('DRAFT', 'CANCELLED')
        GROUP BY inv.customer.id, inv.customerName
        ORDER BY inv.customerName
        """)
    List<Object[]> findCustomerWiseSales(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // SALES RETURNS DETAIL
    @Query("""
        SELECT
            sr.id,
            sr.returnNumber,
            sr.returnDate,
            sr.salesInvoice.invoiceNumber,
            sr.salesInvoice.customerName,
            sri.productName,
            sri.returnQuantity,
            sri.returnUnitPrice,
            sri.returnTotal
        FROM SalesReturnItem sri
        JOIN sri.salesReturn sr
        WHERE sr.returnDate BETWEEN :startDate AND :endDate
          AND sr.returnStatus = 'RETURNED'
        ORDER BY sr.returnDate DESC, sr.id DESC
        """)
    List<Object[]> findSalesReturnDetails(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // SALES RETURN SUMMARY
    @Query("""
        SELECT COALESCE(SUM(sr.totalReturnAmount), 0)
        FROM SalesReturn sr
        WHERE sr.returnDate BETWEEN :startDate AND :endDate
          AND sr.returnStatus = 'RETURNED'
        """)
    Object findTotalSalesReturns(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // SALES SUMMARY: ORIGINAL INVOICE TOTAL
    @Query("""
        SELECT COALESCE(SUM(inv.grandTotal), 0)
        FROM SalesInvoice inv
        WHERE inv.invoiceDate BETWEEN :startDate AND :endDate
          AND inv.invoiceStatus NOT IN ('DRAFT', 'CANCELLED')
        """)
    Object findGrossSales(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // SALES SUMMARY: ADJUSTED INVOICE TOTAL
    @Query("""
        SELECT COALESCE(SUM(inv.adjustedGrandTotal), 0)
        FROM SalesInvoice inv
        WHERE inv.invoiceDate BETWEEN :startDate AND :endDate
          AND inv.invoiceStatus NOT IN ('DRAFT', 'CANCELLED')
        """)
    Object findAdjustedSales(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // SALES SUMMARY: TOTAL PAID
    @Query("""
        SELECT COALESCE(SUM(cp.amount), 0)
        FROM CustomerPayment cp
        WHERE cp.paymentDate BETWEEN :startDate AND :endDate
          AND cp.paymentStatus = 'COMPLETED'
        """)
    Object findTotalCollections(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // SALES SUMMARY: OUTSTANDING
    @Query("""
        SELECT COALESCE(SUM(inv.balanceDue), 0)
        FROM SalesInvoice inv
        WHERE inv.invoiceDate BETWEEN :startDate AND :endDate
          AND inv.invoiceStatus NOT IN ('DRAFT', 'CANCELLED')
        """)
    Object findTotalOutstanding(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // INVOICE-WISE REPORT
    @Query("""
        SELECT inv
        FROM SalesInvoice inv
        WHERE inv.invoiceDate BETWEEN :startDate AND :endDate
          AND inv.invoiceStatus NOT IN ('DRAFT', 'CANCELLED')
        ORDER BY inv.invoiceDate DESC, inv.id DESC
        """)
    List<SalesInvoice> findInvoiceWiseSales(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}