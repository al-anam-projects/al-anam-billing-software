
package org.example.backend.salesinvoice.repo;

import org.example.backend.salesinvoice.entity.SalesInvoiceItem;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SalesInvoiceItemRepository extends JpaRepository<SalesInvoiceItem, Long> {

    // Get all products belonging to an invoice
    List<SalesInvoiceItem> findBySalesInvoiceId(Long salesInvoiceId);


    // Get invoice products in ID order
    List<SalesInvoiceItem> findBySalesInvoiceIdOrderByIdAsc(Long salesInvoiceId);


    // Find a specific item inside an invoice
    Optional<SalesInvoiceItem> findByIdAndSalesInvoiceId(
            Long id,
            Long salesInvoiceId
    );


    // Count products in an invoice
    long countBySalesInvoiceId(Long salesInvoiceId);


    // Check whether an invoice contains a particular product
    boolean existsBySalesInvoiceIdAndProductId(
            Long salesInvoiceId,
            Long productId
    );
}
