
package org.example.backend.dashboard.repo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import org.springframework.stereotype.Repository;

@Repository
public class DashboardRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public Long countProducts() {
        return entityManager.createQuery(
                "SELECT COUNT(p) FROM Product p WHERE p.status = true",
                Long.class
        ).getSingleResult();
    }

    public Long countCategories() {
        return entityManager.createQuery(
                "SELECT COUNT(c) FROM Category c WHERE c.status = true",
                Long.class
        ).getSingleResult();
    }

    public Long countSuppliers() {
        return entityManager.createQuery(
                "SELECT COUNT(s) FROM Supplier s",
                Long.class
        ).getSingleResult();
    }

    public Long countCustomers() {
        return entityManager.createQuery(
                "SELECT COUNT(c) FROM Customer c",
                Long.class
        ).getSingleResult();
    }

    public Long countPurchaseBills() {
        return entityManager.createQuery(
                "SELECT COUNT(b) FROM SupplierBill b",
                Long.class
        ).getSingleResult();
    }

    public BigDecimal totalPurchaseAmount() {
        BigDecimal result = entityManager.createQuery(
                "SELECT COALESCE(SUM(b.totalAmount), 0) FROM SupplierBill b",
                BigDecimal.class
        ).getSingleResult();

        return result == null ? BigDecimal.ZERO : result;
    }

    public BigDecimal purchaseAmountBetween(
            LocalDate startDate,
            LocalDate endDate
    ) {
        BigDecimal result = entityManager.createQuery(
                        """
                        SELECT COALESCE(SUM(b.totalAmount), 0)
                        FROM SupplierBill b
                        WHERE b.purchaseDate BETWEEN :startDate AND :endDate
                        """,
                        BigDecimal.class
                )
                .setParameter("startDate", startDate)
                .setParameter("endDate", endDate)
                .getSingleResult();

        return result == null ? BigDecimal.ZERO : result;
    }

    public Long countConfirmedInvoices() {
        return entityManager.createQuery(
                """
                SELECT COUNT(i)
                FROM SalesInvoice i
                WHERE i.invoiceStatus = 'CONFIRMED'
                """,
                Long.class
        ).getSingleResult();
    }

    public BigDecimal totalSalesBetween(
            LocalDate startDate,
            LocalDate endDate
    ) {
        BigDecimal result = entityManager.createQuery(
                        """
                        SELECT COALESCE(SUM(i.adjustedGrandTotal), 0)
                        FROM SalesInvoice i
                        WHERE i.invoiceStatus = 'CONFIRMED'
                          AND i.invoiceDate BETWEEN :startDate AND :endDate
                        """,
                        BigDecimal.class
                )
                .setParameter("startDate", startDate)
                .setParameter("endDate", endDate)
                .getSingleResult();

        return result == null ? BigDecimal.ZERO : result;
    }

    public BigDecimal totalSales() {
        BigDecimal result = entityManager.createQuery(
                """
                SELECT COALESCE(SUM(i.adjustedGrandTotal), 0)
                FROM SalesInvoice i
                WHERE i.invoiceStatus = 'CONFIRMED'
                """,
                BigDecimal.class
        ).getSingleResult();

        return result == null ? BigDecimal.ZERO : result;
    }

    public BigDecimal totalReturns() {
        BigDecimal result = entityManager.createQuery(
                """
                SELECT COALESCE(SUM(i.totalReturnedAmount), 0)
                FROM SalesInvoice i
                WHERE i.invoiceStatus = 'CONFIRMED'
                """,
                BigDecimal.class
        ).getSingleResult();

        return result == null ? BigDecimal.ZERO : result;
    }

    public BigDecimal totalOutstanding() {
        BigDecimal result = entityManager.createQuery(
                """
                SELECT COALESCE(SUM(i.balanceDue), 0)
                FROM SalesInvoice i
                WHERE i.invoiceStatus = 'CONFIRMED'
                """,
                BigDecimal.class
        ).getSingleResult();

        return result == null ? BigDecimal.ZERO : result;
    }

    public BigDecimal totalPaymentsReceived() {
        BigDecimal result = entityManager.createQuery(
                """
                SELECT COALESCE(SUM(p.amount), 0)
                FROM CustomerPayment p
                WHERE p.paymentStatus = 'COMPLETED'
                  AND p.salesInvoice.invoiceStatus = 'CONFIRMED'
                """,
                BigDecimal.class
        ).getSingleResult();

        return result == null ? BigDecimal.ZERO : result;
    }

    public Long countInvoicesByPaymentStatus(String status) {
        return entityManager.createQuery(
                        """
                        SELECT COUNT(i)
                        FROM SalesInvoice i
                        WHERE i.invoiceStatus = 'CONFIRMED'
                          AND i.paymentStatus = :status
                        """,
                        Long.class
                )
                .setParameter("status", status)
                .getSingleResult();
    }

    public List<Object[]> findTopSellingProducts(
            LocalDate startDate,
            LocalDate endDate,
            int limit
    ) {
        return entityManager.createQuery(
                        """
                        SELECT p.id, p.productName, p.sku,
                               SUM(item.quantity),
                               SUM(item.lineTotal)
                        FROM SalesInvoiceItem item
                        JOIN item.product p
                        JOIN item.salesInvoice i
                        WHERE i.invoiceStatus = 'CONFIRMED'
                          AND i.invoiceDate BETWEEN :startDate AND :endDate
                        GROUP BY p.id, p.productName, p.sku
                        ORDER BY SUM(item.quantity) DESC
                        """,
                        Object[].class
                )
                .setParameter("startDate", startDate)
                .setParameter("endDate", endDate)
                .setMaxResults(limit)
                .getResultList();
    }

    public List<Object[]> findLeastSellingProducts(
            LocalDate startDate,
            LocalDate endDate,
            int limit
    ) {
        return entityManager.createQuery(
                        """
                        SELECT p.id, p.productName, p.sku,
                               SUM(item.quantity),
                               SUM(item.lineTotal)
                        FROM SalesInvoiceItem item
                        JOIN item.product p
                        JOIN item.salesInvoice i
                        WHERE i.invoiceStatus = 'CONFIRMED'
                          AND i.invoiceDate BETWEEN :startDate AND :endDate
                        GROUP BY p.id, p.productName, p.sku
                        ORDER BY SUM(item.quantity) ASC
                        """,
                        Object[].class
                )
                .setParameter("startDate", startDate)
                .setParameter("endDate", endDate)
                .setMaxResults(limit)
                .getResultList();
    }

    public List<Object[]> findNeverSoldProducts(int limit) {
        return entityManager.createQuery(
                        """
                        SELECT p.id, p.productName, p.sku
                        FROM Product p
                        WHERE p.status = true
                          AND NOT EXISTS (
                              SELECT item.id
                              FROM SalesInvoiceItem item
                              JOIN item.salesInvoice i
                              WHERE item.product = p
                                AND i.invoiceStatus = 'CONFIRMED'
                          )
                        ORDER BY p.productName ASC
                        """,
                        Object[].class
                )
                .setMaxResults(limit)
                .getResultList();
    }

    public List<Object[]> findCategoryPerformance(
            LocalDate startDate,
            LocalDate endDate
    ) {
        return entityManager.createQuery(
                        """
                        SELECT c.id, c.categoryName,
                               SUM(item.lineTotal),
                               SUM(item.quantity)
                        FROM SalesInvoiceItem item
                        JOIN item.product p
                        JOIN p.category c
                        JOIN item.salesInvoice i
                        WHERE i.invoiceStatus = 'CONFIRMED'
                          AND i.invoiceDate BETWEEN :startDate AND :endDate
                        GROUP BY c.id, c.categoryName
                        ORDER BY SUM(item.lineTotal) DESC
                        """,
                        Object[].class
                )
                .setParameter("startDate", startDate)
                .setParameter("endDate", endDate)
                .getResultList();
    }


    public BigDecimal totalQuantitySold() {
        BigDecimal result = entityManager.createQuery(
                """
                SELECT COALESCE(SUM(item.quantity), 0)
                FROM SalesInvoiceItem item
                JOIN item.salesInvoice i
                WHERE i.invoiceStatus = 'CONFIRMED'
                """,
                BigDecimal.class
        ).getSingleResult();

        return result == null ? BigDecimal.ZERO : result;
    }

    public Long countDistinctProductsSold() {
        return entityManager.createQuery(
                """
                SELECT COUNT(DISTINCT item.product.id)
                FROM SalesInvoiceItem item
                JOIN item.salesInvoice i
                WHERE i.invoiceStatus = 'CONFIRMED'
                """,
                Long.class
        ).getSingleResult();
    }

}
