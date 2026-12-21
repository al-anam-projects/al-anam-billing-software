
package org.example.backend.salesinvoice.repo;

import org.example.backend.salesinvoice.entity.CustomerPayment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CustomerPaymentRepository extends JpaRepository<CustomerPayment, Long> {

    // Get all payments for an invoice
    List<CustomerPayment> findBySalesInvoiceIdOrderByPaymentDateDesc(Long salesInvoiceId);


    // Get completed payments for an invoice
    List<CustomerPayment> findBySalesInvoiceIdAndPaymentStatusOrderByPaymentDateDesc(
            Long salesInvoiceId,
            String paymentStatus
    );


    // Calculate total completed payments for an invoice
    List<CustomerPayment> findBySalesInvoiceIdAndPaymentStatus(
            Long salesInvoiceId,
            String paymentStatus
    );


    // Get payment history within a date range
    List<CustomerPayment> findByPaymentDateBetweenOrderByPaymentDateDesc(
            LocalDate startDate,
            LocalDate endDate
    );


    // Get payments by payment method
    List<CustomerPayment> findByPaymentMethodAndPaymentDateBetweenOrderByPaymentDateDesc(
            String paymentMethod,
            LocalDate startDate,
            LocalDate endDate
    );
}
