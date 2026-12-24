
        package org.example.backend.supplier.repo;

import org.example.backend.supplier.entity.SupplierBill;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SupplierBillRepository
        extends JpaRepository<SupplierBill, Long> {

    // Find all bills belonging to a supplier
    List<SupplierBill> findBySupplierId(Long supplierId);

    // Find bills by purchase date
    List<SupplierBill> findByPurchaseDate(LocalDate purchaseDate);

    // Find bills between two dates
    List<SupplierBill> findByPurchaseDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );

    // Check duplicate invoice number for the same supplier
    boolean existsBySupplierIdAndSupplierInvoiceNumber(
            Long supplierId,
            String supplierInvoiceNumber
    );

    // Search supplier bills by invoice number
    List<SupplierBill> findBySupplierInvoiceNumberContainingIgnoreCase(
            String invoiceNumber
    );


    // PAGINATION METHODS

    // Get all supplier bills with pagination
    Page<SupplierBill> findAll(Pageable pageable);

    // Get supplier bills by supplier with pagination
    Page<SupplierBill> findBySupplierId(
            Long supplierId,
            Pageable pageable
    );

    // Get bills by purchase date with pagination
    Page<SupplierBill> findByPurchaseDate(
            LocalDate purchaseDate,
            Pageable pageable
    );

    // Get bills between two dates with pagination
    Page<SupplierBill> findByPurchaseDateBetween(
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable
    );

    // Search invoice number with pagination
    Page<SupplierBill> findBySupplierInvoiceNumberContainingIgnoreCase(
            String invoiceNumber,
            Pageable pageable
    );
}
