
package org.example.backend.supplier.repo;

import org.example.backend.supplier.entity.Supplier;
import org.example.backend.supplier.entity.SupplierStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    // Check duplicate GST number
    boolean existsByGstNumber(String gstNumber);

    // Check duplicate GST number excluding current supplier during update
    boolean existsByGstNumberAndIdNot(String gstNumber, Long id);

    // Get suppliers by status
    List<Supplier> findByStatus(SupplierStatus status);

    // Search active suppliers by name or phone number
    List<Supplier>
    findByStatusAndSupplierNameContainingIgnoreCaseOrStatusAndPhoneNumberContaining(
            SupplierStatus status1,
            String supplierName,
            SupplierStatus status2,
            String phoneNumber
    );
}
