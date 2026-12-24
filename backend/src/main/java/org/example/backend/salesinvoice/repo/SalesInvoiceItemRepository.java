
package org.example.backend.salesinvoice.repo;

import org.example.backend.salesinvoice.entity.SalesInvoiceItem;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SalesInvoiceItemRepository extends JpaRepository<SalesInvoiceItem, Long> {

    List<SalesInvoiceItem> findBySalesInvoiceId(Long salesInvoiceId);

    List<SalesInvoiceItem> findBySalesInvoiceIdOrderByIdAsc(Long salesInvoiceId);

    Optional<SalesInvoiceItem> findByIdAndSalesInvoiceId(
            Long id,
            Long salesInvoiceId
    );

    long countBySalesInvoiceId(Long salesInvoiceId);

    boolean existsBySalesInvoiceIdAndProductId(
            Long salesInvoiceId,
            Long productId
    );

    Optional<SalesInvoiceItem> findByIdAndSalesInvoiceIdAndProductId(
            Long id,
            Long salesInvoiceId,
            Long productId
    );
}
