
package org.example.backend.salesinvoice.repo;

import org.example.backend.salesinvoice.entity.SalesReturn;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SalesReturnRepository extends JpaRepository<SalesReturn, Long> {

    // Find return by unique return number
    Optional<SalesReturn> findByReturnNumber(String returnNumber);

    boolean existsByReturnNumber(String returnNumber);

    // All returns linked to an original invoice
    List<SalesReturn> findBySalesInvoiceIdOrderByReturnDateDesc(
            Long salesInvoiceId
    );

    // All returns
    List<SalesReturn> findAllByOrderByReturnDateDesc();

    // Returns within a date range
    List<SalesReturn> findByReturnDateBetweenOrderByReturnDateDesc(
            LocalDate startDate,
            LocalDate endDate
    );

    // Return history for a customer
    List<SalesReturn> findBySalesInvoiceCustomerIdOrderByReturnDateDesc(
            Long customerId
    );

    // Returns for an invoice within a date range
    List<SalesReturn> findBySalesInvoiceIdAndReturnDateBetweenOrderByReturnDateDesc(
            Long salesInvoiceId,
            LocalDate startDate,
            LocalDate endDate
    );

    // Returns for a particular business
    List<SalesReturn> findBySalesInvoiceBusinessSettingsIdOrderByReturnDateDesc(
            Long businessSettingsId
    );

    // Returns for a business within a date range
    List<SalesReturn> findBySalesInvoiceBusinessSettingsIdAndReturnDateBetweenOrderByReturnDateDesc(
            Long businessSettingsId,
            LocalDate startDate,
            LocalDate endDate
    );
}
