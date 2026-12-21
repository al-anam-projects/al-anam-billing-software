
package org.example.backend.salesinvoice.repo;

import org.example.backend.salesinvoice.entity.SalesInvoice;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SalesInvoiceRepository extends JpaRepository<SalesInvoice, Long> {

    // Find invoice using its unique invoice number
    Optional<SalesInvoice> findByInvoiceNumber(String invoiceNumber);


    // Check whether invoice number already exists
    boolean existsByInvoiceNumber(String invoiceNumber);


    // Get all invoices belonging to a customer
    List<SalesInvoice> findByCustomerIdOrderByInvoiceDateDesc(Long customerId);


    // Get invoices by invoice status
    List<SalesInvoice> findByInvoiceStatusOrderByInvoiceDateDesc(String invoiceStatus);


    // Get invoices by payment status
    List<SalesInvoice> findByPaymentStatusOrderByInvoiceDateDesc(String paymentStatus);


    // Get invoices within a date range
    List<SalesInvoice> findByInvoiceDateBetweenOrderByInvoiceDateDesc(
            LocalDate startDate,
            LocalDate endDate
    );


    // Get invoices for a customer within a date range
    List<SalesInvoice> findByCustomerIdAndInvoiceDateBetweenOrderByInvoiceDateDesc(
            Long customerId,
            LocalDate startDate,
            LocalDate endDate
    );


    // Get invoices belonging to a business settings profile
    List<SalesInvoice> findByBusinessSettingsIdOrderByInvoiceDateDesc(Long businessSettingsId);
}
