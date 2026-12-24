
package org.example.backend.purchasereport.repo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.example.backend.purchasereport.dto.PurchaseProductWiseResponse;
import org.example.backend.purchasereport.dto.PurchaseSupplierWiseResponse;
import org.example.backend.supplier.entity.SupplierBill;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PurchaseReportRepository
        extends JpaRepository<SupplierBill, Long> {

    // TOTAL PURCHASE BILLS
    @Query("""
        SELECT COUNT(b)
        FROM SupplierBill b
        WHERE b.purchaseDate BETWEEN :startDate AND :endDate
    """)
    Long countBills(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );


    // TOTAL PURCHASE AMOUNT
    @Query("""
        SELECT COALESCE(SUM(b.totalAmount), 0)
        FROM SupplierBill b
        WHERE b.purchaseDate BETWEEN :startDate AND :endDate
    """)
    BigDecimal getTotalPurchaseAmount(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );


    // TOTAL ITEM ENTRIES
    @Query("""
        SELECT COUNT(i)
        FROM SupplierBillItem i
        WHERE i.supplierBill.purchaseDate BETWEEN :startDate AND :endDate
    """)
    Long countItems(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );


    // TOTAL PURCHASE QUANTITY
    @Query("""
        SELECT COALESCE(SUM(i.quantity), 0)
        FROM SupplierBillItem i
        WHERE i.supplierBill.purchaseDate BETWEEN :startDate AND :endDate
    """)
    BigDecimal getTotalQuantity(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );


    // PRODUCT-WISE PURCHASE REPORT
    @Query("""
        SELECT new org.example.backend.purchasereport.dto.PurchaseProductWiseResponse(
            i.supplierProductName,
            COUNT(i),
            SUM(i.quantity),
            SUM(i.totalAmount)
        )
        FROM SupplierBillItem i
        WHERE i.supplierBill.purchaseDate BETWEEN :startDate AND :endDate
        GROUP BY i.supplierProductName
        ORDER BY SUM(i.totalAmount) DESC
    """)
    List<PurchaseProductWiseResponse> getProductWiseReport(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );


    // SUPPLIER-WISE PURCHASE REPORT
    @Query("""
        SELECT new org.example.backend.purchasereport.dto.PurchaseSupplierWiseResponse(
            s.id,
            s.supplierName,
            COUNT(b),
            SUM(b.totalAmount)
        )
        FROM SupplierBill b
        JOIN b.supplier s
        WHERE b.purchaseDate BETWEEN :startDate AND :endDate
        GROUP BY s.id, s.supplierName
        ORDER BY SUM(b.totalAmount) DESC
    """)
    List<PurchaseSupplierWiseResponse> getSupplierWiseReport(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );


    // BILL-WISE PURCHASE REPORT
    @Query("""
        SELECT b
        FROM SupplierBill b
        JOIN FETCH b.supplier s
        WHERE b.purchaseDate BETWEEN :startDate AND :endDate
        ORDER BY b.purchaseDate DESC, b.id DESC
    """)
    List<SupplierBill> getBillWiseReport(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

}
