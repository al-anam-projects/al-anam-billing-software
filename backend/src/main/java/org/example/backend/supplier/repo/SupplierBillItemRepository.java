package org.example.backend.supplier.repo;


import org.example.backend.supplier.entity.SupplierBillItem;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SupplierBillItemRepository
        extends JpaRepository<SupplierBillItem, Long> {

    // Get all items belonging to a supplier bill
    List<SupplierBillItem> findBySupplierBillId(Long supplierBillId);



    // Search supplier invoice product names
    List<SupplierBillItem> findBySupplierProductNameContainingIgnoreCase(
            String supplierProductName
    );

    // Delete all items belonging to a supplier bill
    void deleteBySupplierBillId(Long supplierBillId);
}
