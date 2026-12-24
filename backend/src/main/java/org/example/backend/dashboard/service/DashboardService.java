
package org.example.backend.dashboard.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.example.backend.dashboard.dto.DashboardResponse;
import org.example.backend.dashboard.dto.DashboardResponse.CategoryPerformance;
import org.example.backend.dashboard.dto.DashboardResponse.TopProduct;
import org.example.backend.dashboard.repo.DashboardRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final DashboardRepository dashboardRepository;

    public DashboardResponse getDashboard(
            LocalDate startDate,
            LocalDate endDate
    ) {

        // DEFAULT DATE RANGE
        if (startDate == null) {
            startDate = LocalDate.now().withDayOfMonth(1);
        }

        if (endDate == null) {
            endDate = LocalDate.now();
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date"
            );
        }

        DashboardResponse response = new DashboardResponse();

        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);

        // ==========================================
        // OVERVIEW
        // ==========================================

        DashboardResponse.Overview overview =
                new DashboardResponse.Overview();

        overview.setTotalProducts(
                dashboardRepository.countProducts()
        );

        overview.setTotalCategories(
                dashboardRepository.countCategories()
        );

        overview.setTotalSuppliers(
                dashboardRepository.countSuppliers()
        );

        overview.setTotalCustomers(
                dashboardRepository.countCustomers()
        );

        overview.setTotalPurchaseBills(
                dashboardRepository.countPurchaseBills()
        );

        overview.setTotalSalesInvoices(
                dashboardRepository.countConfirmedInvoices()
        );

        overview.setTotalSalesAmount(
                dashboardRepository.totalSales()
        );

        overview.setTotalPurchaseAmount(
                dashboardRepository.totalPurchaseAmount()
        );

        response.setOverview(overview);

        // ==========================================
        // SALES
        // ==========================================

        DashboardResponse.Sales sales =
                new DashboardResponse.Sales();

        sales.setTotalSales(
                dashboardRepository.totalSales()
        );

        sales.setTodaySales(
                dashboardRepository.totalSalesBetween(
                        today,
                        today
                )
        );

        sales.setMonthSales(
                dashboardRepository.totalSalesBetween(
                        monthStart,
                        today
                )
        );

        sales.setTotalReturns(
                dashboardRepository.totalReturns()
        );

        sales.setTotalPaymentsReceived(
                dashboardRepository.totalPaymentsReceived()
        );

        sales.setOutstandingAmount(
                dashboardRepository.totalOutstanding()
        );

        sales.setTotalInvoices(
                dashboardRepository.countConfirmedInvoices()
        );

        sales.setPaidInvoices(
                dashboardRepository.countInvoicesByPaymentStatus(
                        "PAID"
                )
        );

        sales.setPartiallyPaidInvoices(
                dashboardRepository.countInvoicesByPaymentStatus(
                        "PARTIALLY_PAID"
                )
        );

        sales.setUnpaidInvoices(
                dashboardRepository.countInvoicesByPaymentStatus(
                        "UNPAID"
                )
        );

        response.setSales(sales);

        // ==========================================
        // PRODUCTS
        // ==========================================

        DashboardResponse.Products products =
                new DashboardResponse.Products();

        // Total active products
        products.setTotalProducts(
                dashboardRepository.countProducts()
        );

        // Total quantity sold
        products.setTotalQuantitySold(
                dashboardRepository.totalQuantitySold()
        );

        // Number of distinct products sold
        products.setProductsSold(
                dashboardRepository.countDistinctProductsSold()
        );

        // ==========================================
        // TOP SELLING PRODUCTS
        // ==========================================

        List<Object[]> topRows =
                dashboardRepository.findTopSellingProducts(
                        startDate,
                        endDate,
                        10
                );

        List<TopProduct> topProducts =
                mapProducts(topRows);

        response.setTopSellingProducts(topProducts);

        // ==========================================
        // LEAST SELLING PRODUCTS
        // ==========================================

        List<Object[]> leastRows =
                dashboardRepository.findLeastSellingProducts(
                        startDate,
                        endDate,
                        10
                );

        List<TopProduct> leastProducts =
                mapProducts(leastRows);

        response.setLeastSellingProducts(leastProducts);

        // ==========================================
        // NEVER SOLD PRODUCTS
        // ==========================================

        List<Object[]> neverRows =
                dashboardRepository.findNeverSoldProducts(10);

        List<TopProduct> neverProducts =
                mapNeverSoldProducts(neverRows);

        response.setNeverSoldProducts(neverProducts);

        products.setProductsNeverSold(
                (long) neverProducts.size()
        );

        response.setProducts(products);

        // ==========================================
        // PURCHASES
        // ==========================================

        DashboardResponse.Purchases purchases =
                new DashboardResponse.Purchases();

        purchases.setTotalPurchaseAmount(
                dashboardRepository.totalPurchaseAmount()
        );

        purchases.setThisMonthPurchaseAmount(
                dashboardRepository.purchaseAmountBetween(
                        monthStart,
                        today
                )
        );

        purchases.setTotalPurchaseBills(
                dashboardRepository.countPurchaseBills()
        );

        response.setPurchases(purchases);

        // ==========================================
        // CUSTOMERS
        // ==========================================

        DashboardResponse.Customers customers =
                new DashboardResponse.Customers();

        customers.setTotalCustomers(
                dashboardRepository.countCustomers()
        );

        customers.setOutstandingAmount(
                dashboardRepository.totalOutstanding()
        );

        customers.setTotalPaymentsReceived(
                dashboardRepository.totalPaymentsReceived()
        );

        response.setCustomers(customers);

        // ==========================================
        // CATEGORY PERFORMANCE
        // ==========================================

        List<Object[]> categoryRows =
                dashboardRepository.findCategoryPerformance(
                        startDate,
                        endDate
                );

        response.setCategoryPerformance(
                mapCategories(categoryRows)
        );

        return response;
    }

    // ==========================================
    // MAP TOP / LEAST SELLING PRODUCTS
    // ==========================================

    private List<TopProduct> mapProducts(
            List<Object[]> rows
    ) {

        List<TopProduct> products = new ArrayList<>();

        for (Object[] row : rows) {

            TopProduct product = new TopProduct();

            product.setProductId((Long) row[0]);

            product.setProductName((String) row[1]);

            product.setSku((String) row[2]);

            product.setQuantitySold(
                    toBigDecimal(row[3])
            );

            product.setSalesAmount(
                    toBigDecimal(row[4])
            );

            products.add(product);
        }

        return products;
    }

    // ==========================================
    // MAP NEVER SOLD PRODUCTS
    // ==========================================

    private List<TopProduct> mapNeverSoldProducts(
            List<Object[]> rows
    ) {

        List<TopProduct> products = new ArrayList<>();

        for (Object[] row : rows) {

            TopProduct product = new TopProduct();

            product.setProductId((Long) row[0]);

            product.setProductName((String) row[1]);

            product.setSku((String) row[2]);

            product.setQuantitySold(BigDecimal.ZERO);

            product.setSalesAmount(BigDecimal.ZERO);

            products.add(product);
        }

        return products;
    }

    // ==========================================
    // MAP CATEGORY PERFORMANCE
    // ==========================================

    private List<CategoryPerformance> mapCategories(
            List<Object[]> rows
    ) {

        List<CategoryPerformance> categories =
                new ArrayList<>();

        for (Object[] row : rows) {

            CategoryPerformance category =
                    new CategoryPerformance();

            category.setCategoryId((Long) row[0]);

            category.setCategoryName((String) row[1]);

            category.setSalesAmount(
                    toBigDecimal(row[2])
            );

            category.setQuantitySold(
                    toBigDecimal(row[3])
            );

            categories.add(category);
        }

        return categories;
    }

    // ==========================================
    // BIGDECIMAL CONVERSION
    // ==========================================

    private BigDecimal toBigDecimal(Object value) {

        if (value == null) {
            return BigDecimal.ZERO;
        }

        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }

        return new BigDecimal(value.toString());
    }
}
