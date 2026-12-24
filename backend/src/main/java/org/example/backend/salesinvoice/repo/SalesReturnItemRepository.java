
package org.example.backend.salesinvoice.repo;

import org.example.backend.salesinvoice.entity.SalesReturnItem;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalesReturnItemRepository extends JpaRepository<SalesReturnItem, Long> {

    // Items belonging to a return document
    List<SalesReturnItem> findBySalesReturnId(Long salesReturnId);

    List<SalesReturnItem> findBySalesReturnIdOrderByIdAsc(
            Long salesReturnId
    );

    // Return history for an original invoice item
    List<SalesReturnItem> findBySalesInvoiceItemId(
            Long salesInvoiceItemId
    );

    // Find a particular invoice item within a return
    List<SalesReturnItem> findBySalesReturnIdAndSalesInvoiceItemId(
            Long salesReturnId,
            Long salesInvoiceItemId
    );

    long countBySalesReturnId(Long salesReturnId);

    boolean existsBySalesInvoiceItemId(Long salesInvoiceItemId);

    // All returned quantities for an original invoice item
    List<SalesReturnItem>
    findBySalesInvoiceItem_IdAndSalesReturn_ReturnStatus(
            Long salesInvoiceItemId,
            String returnStatus
    );

    // All returned items for an original invoice
    List<SalesReturnItem>
    findBySalesInvoiceItem_SalesInvoice_IdAndSalesReturn_ReturnStatus(
            Long salesInvoiceId,
            String returnStatus
    );
}
