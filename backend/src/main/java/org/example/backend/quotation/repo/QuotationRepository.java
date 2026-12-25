
package org.example.backend.quotation.repo;

import org.example.backend.quotation.entity.Quotation;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface QuotationRepository extends JpaRepository<Quotation, Long> {

    // ==========================================
    // FIND BY QUOTATION NUMBER
    // ==========================================

    Optional<Quotation> findByQuotationNumber(String quotationNumber);

    boolean existsByQuotationNumber(String quotationNumber);


    // ==========================================
    // FIND LATEST QUOTATION NUMBER BY PREFIX
    // Example: VLX/2026/QT/00001
    // ==========================================

    Optional<Quotation> findTopByQuotationNumberStartingWithOrderByQuotationNumberDesc(
            String prefix
    );


    // ==========================================
    // FIND BY CUSTOMER
    // ==========================================

    List<Quotation> findByCustomerIdOrderByQuotationDateDesc(
            Long customerId
    );


    // ==========================================
    // FIND BY QUOTATION STATUS
    // DRAFT, SENT, ACCEPTED, REJECTED,
    // EXPIRED, CONVERTED
    // ==========================================

    List<Quotation> findByQuotationStatusOrderByQuotationDateDesc(
            String quotationStatus
    );


    // ==========================================
    // FIND BY DATE RANGE
    // ==========================================

    List<Quotation> findByQuotationDateBetweenOrderByQuotationDateDesc(
            LocalDate startDate,
            LocalDate endDate
    );


    // ==========================================
    // FIND BY CUSTOMER AND DATE RANGE
    // ==========================================

    List<Quotation> findByCustomerIdAndQuotationDateBetweenOrderByQuotationDateDesc(
            Long customerId,
            LocalDate startDate,
            LocalDate endDate
    );


    // ==========================================
    // FIND BY BUSINESS SETTINGS
    // ==========================================

    List<Quotation> findByBusinessSettingsIdOrderByQuotationDateDesc(
            Long businessSettingsId
    );


    // ==========================================
    // FIND BY STATUS AND CUSTOMER
    // ==========================================

    List<Quotation> findByQuotationStatusAndCustomerIdOrderByQuotationDateDesc(
            String quotationStatus,
            Long customerId
    );


    // ==========================================
    // FIND BY ID AND CUSTOMER
    // ==========================================

    Optional<Quotation> findByIdAndCustomerId(
            Long id,
            Long customerId
    );


    // ==========================================
    // FIND BY CONVERSION STATUS
    // ==========================================

    List<Quotation> findByConvertedToInvoiceOrderByQuotationDateDesc(
            Boolean convertedToInvoice
    );


    // ==========================================
    // FIND EXPIRED QUOTATIONS
    // ==========================================

    List<Quotation> findByValidUntilBeforeAndConvertedToInvoiceFalse(
            LocalDate date
    );


    // ==========================================
    // LOCK QUOTATION BY ID
    // Used during quotation-to-invoice conversion
    // ==========================================

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT q FROM Quotation q WHERE q.id = :quotationId")
    Optional<Quotation> findByIdForUpdate(
            @Param("quotationId") Long quotationId
    );


    // ==========================================
    // LOCK QUOTATION BY NUMBER
    // ==========================================

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT q FROM Quotation q WHERE q.quotationNumber = :quotationNumber")
    Optional<Quotation> findByQuotationNumberForUpdate(
            @Param("quotationNumber") String quotationNumber
    );

}
