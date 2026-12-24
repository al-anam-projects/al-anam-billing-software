
package org.example.backend.salesinvoice.repo;

import org.example.backend.salesinvoice.entity.SalesInvoice;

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
public interface SalesInvoiceRepository
        extends JpaRepository<SalesInvoice, Long> {

    // ==========================================
    // FIND BY INVOICE NUMBER
    // ==========================================

    Optional<SalesInvoice> findByInvoiceNumber(String invoiceNumber);

    boolean existsByInvoiceNumber(String invoiceNumber);


    // ==========================================
    // FIND LATEST INVOICE NUMBER BY PREFIX
    // Used for sequential invoice numbering
    // Example: VLX/2026/SA/00001
    // ==========================================

    Optional<SalesInvoice> findTopByInvoiceNumberStartingWithOrderByInvoiceNumberDesc(
            String prefix
    );


    // ==========================================
    // FIND BY CUSTOMER
    // ==========================================

    List<SalesInvoice> findByCustomerIdOrderByInvoiceDateDesc(
            Long customerId
    );


    // ==========================================
    // FIND BY INVOICE STATUS
    // ==========================================

    List<SalesInvoice> findByInvoiceStatusOrderByInvoiceDateDesc(
            String invoiceStatus
    );


    // ==========================================
    // FIND BY PAYMENT STATUS
    // ==========================================

    List<SalesInvoice> findByPaymentStatusOrderByInvoiceDateDesc(
            String paymentStatus
    );


    // ==========================================
    // FIND BY DATE RANGE
    // ==========================================

    List<SalesInvoice> findByInvoiceDateBetweenOrderByInvoiceDateDesc(
            LocalDate startDate,
            LocalDate endDate
    );


    // ==========================================
    // FIND BY CUSTOMER AND DATE RANGE
    // ==========================================

    List<SalesInvoice> findByCustomerIdAndInvoiceDateBetweenOrderByInvoiceDateDesc(
            Long customerId,
            LocalDate startDate,
            LocalDate endDate
    );


    // ==========================================
    // FIND BY BUSINESS SETTINGS
    // ==========================================

    List<SalesInvoice> findByBusinessSettingsIdOrderByInvoiceDateDesc(
            Long businessSettingsId
    );


    // ==========================================
    // FIND BY INVOICE AND PAYMENT STATUS
    // ==========================================

    List<SalesInvoice> findByInvoiceStatusAndPaymentStatusOrderByInvoiceDateDesc(
            String invoiceStatus,
            String paymentStatus
    );


    // ==========================================
    // FIND BY ID AND CUSTOMER
    // ==========================================

    Optional<SalesInvoice> findByIdAndCustomerId(
            Long id,
            Long customerId
    );


    // ==========================================
    // LOCK INVOICE BY ID
    // Used during customer payments
    // ==========================================

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT si FROM SalesInvoice si WHERE si.id = :invoiceId")
    Optional<SalesInvoice> findByIdForUpdate(
            @Param("invoiceId") Long invoiceId
    );


    // ==========================================
    // LOCK INVOICE BY INVOICE NUMBER
    // Used during sales returns
    // ==========================================

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT si FROM SalesInvoice si WHERE si.invoiceNumber = :invoiceNumber")
    Optional<SalesInvoice> findByInvoiceNumberForUpdate(
            @Param("invoiceNumber") String invoiceNumber
    );

}
