
package org.example.backend.salesinvoice.repo;

import org.example.backend.salesinvoice.entity.SalesReturn;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SalesReturnRepository extends JpaRepository<SalesReturn, Long> {

    // Find return using unique return number
    Optional<SalesReturn> findByReturnNumber(String returnNumber);


    // Check duplicate return number
    boolean existsByReturnNumber(String returnNumber);


    // Get all returns for an invoice
    List<SalesReturn> findBySalesInvoiceIdOrderByReturnDateDesc(Long salesInvoiceId);


    // Get returns by status
    List<SalesReturn> findByReturnStatusOrderByReturnDateDesc(String returnStatus);


    // Get returns within date range
    List<SalesReturn> findByReturnDateBetweenOrderByReturnDateDesc(
            LocalDate startDate,
            LocalDate endDate
    );


    // Get returns for an invoice by status
    List<SalesReturn> findBySalesInvoiceIdAndReturnStatusOrderByReturnDateDesc(
            Long salesInvoiceId,
            String returnStatus
    );
}
