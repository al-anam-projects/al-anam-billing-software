
package org.example.backend.salesinvoice.repo;

import org.example.backend.salesinvoice.entity.SalesReturnItem;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalesReturnItemRepository extends JpaRepository<SalesReturnItem, Long> {

    // Get all items in a return
    List<SalesReturnItem> findBySalesReturnId(Long salesReturnId);


    // Get return items in ID order
    List<SalesReturnItem> findBySalesReturnIdOrderByIdAsc(Long salesReturnId);


    // Get all returns for an original invoice item
    List<SalesReturnItem> findBySalesInvoiceItemId(Long salesInvoiceItemId);


    // Get return items belonging to a specific return and invoice item
    List<SalesReturnItem> findBySalesReturnIdAndSalesInvoiceItemId(
            Long salesReturnId,
            Long salesInvoiceItemId
    );


    // Count items in a return
    long countBySalesReturnId(Long salesReturnId);


    // Check whether an invoice item has already been returned
    boolean existsBySalesInvoiceItemId(Long salesInvoiceItemId);
}
