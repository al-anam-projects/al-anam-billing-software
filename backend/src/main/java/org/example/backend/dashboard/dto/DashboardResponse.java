
package org.example.backend.dashboard.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

@Data
public class DashboardResponse {

    private Overview overview;
    private Sales sales;
    private Products products;
    private Purchases purchases;
    private Customers customers;

    private List<TopProduct> topSellingProducts;
    private List<TopProduct> leastSellingProducts;
    private List<TopProduct> neverSoldProducts;

    private List<CategoryPerformance> categoryPerformance;

    // ==========================================
    // OVERVIEW
    // ==========================================

    @Data
    public static class Overview {

        private long totalProducts;
        private long totalCategories;
        private long totalSuppliers;
        private long totalCustomers;
        private long totalPurchaseBills;
        private long totalSalesInvoices;

        private BigDecimal totalSalesAmount = BigDecimal.ZERO;
        private BigDecimal totalPurchaseAmount = BigDecimal.ZERO;
    }

    // ==========================================
    // SALES
    // ==========================================

    @Data
    public static class Sales {

        private BigDecimal todaySales = BigDecimal.ZERO;
        private BigDecimal monthSales = BigDecimal.ZERO;
        private BigDecimal totalSales = BigDecimal.ZERO;

        private BigDecimal totalReturns = BigDecimal.ZERO;
        private BigDecimal totalPaymentsReceived = BigDecimal.ZERO;
        private BigDecimal outstandingAmount = BigDecimal.ZERO;

        private long totalInvoices;
        private long paidInvoices;
        private long partiallyPaidInvoices;
        private long unpaidInvoices;
    }

    // ==========================================
    // PRODUCTS
    // ==========================================

    @Data
    public static class Products {

        private long totalProducts;

        // Total units sold
        private BigDecimal totalQuantitySold = BigDecimal.ZERO;

        // Number of distinct products sold
        private long productsSold;

        // Number of products never sold
        private long productsNeverSold;
    }

    // ==========================================
    // PURCHASES
    // ==========================================

    @Data
    public static class Purchases {

        private BigDecimal totalPurchaseAmount = BigDecimal.ZERO;
        private BigDecimal thisMonthPurchaseAmount = BigDecimal.ZERO;

        private long totalPurchaseBills;
    }

    // ==========================================
    // CUSTOMERS
    // ==========================================

    @Data
    public static class Customers {

        private long totalCustomers;

        private BigDecimal outstandingAmount = BigDecimal.ZERO;
        private BigDecimal totalPaymentsReceived = BigDecimal.ZERO;
    }

    // ==========================================
    // TOP / LEAST / NEVER SOLD PRODUCT
    // ==========================================

    @Data
    public static class TopProduct {

        private Long productId;
        private String productName;
        private String sku;

        private BigDecimal quantitySold = BigDecimal.ZERO;
        private BigDecimal salesAmount = BigDecimal.ZERO;
    }

    // ==========================================
    // CATEGORY PERFORMANCE
    // ==========================================

    @Data
    public static class CategoryPerformance {

        private Long categoryId;
        private String categoryName;

        private BigDecimal salesAmount = BigDecimal.ZERO;
        private BigDecimal quantitySold = BigDecimal.ZERO;
    }
}
