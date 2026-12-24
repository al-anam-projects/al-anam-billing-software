package org.example.backend.salesinvoice.repo;

import org.example.backend.salesinvoice.entity.CustomerPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CustomerPaymentRepository
        extends JpaRepository<CustomerPayment, Long> {

    List<CustomerPayment> findBySalesInvoiceIdOrderByPaymentDateDesc(
            Long salesInvoiceId
    );

    List<CustomerPayment> findBySalesInvoiceIdAndPaymentStatusOrderByPaymentDateDesc(
            Long salesInvoiceId,
            String paymentStatus
    );

    List<CustomerPayment> findBySalesInvoiceIdAndPaymentStatus(
            Long salesInvoiceId,
            String paymentStatus
    );

    List<CustomerPayment> findByPaymentDateBetweenOrderByPaymentDateDesc(
            LocalDate startDate,
            LocalDate endDate
    );

    List<CustomerPayment> findByPaymentMethodAndPaymentDateBetweenOrderByPaymentDateDesc(
            String paymentMethod,
            LocalDate startDate,
            LocalDate endDate
    );

    List<CustomerPayment> findBySalesInvoiceIdAndPaymentStatusOrderByIdAsc(
            Long salesInvoiceId,
            String paymentStatus
    );

    List<CustomerPayment> findBySalesInvoiceCustomerIdOrderByPaymentDateDesc(
            Long customerId
    );

    // GET ALL CUSTOMER PAYMENTS
    List<CustomerPayment> findAllByOrderByPaymentDateDesc();
}