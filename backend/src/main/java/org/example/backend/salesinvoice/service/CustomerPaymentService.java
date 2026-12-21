
package org.example.backend.salesinvoice.service;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.example.backend.salesinvoice.entity.SalesInvoice;
import org.example.backend.salesinvoice.entity.CustomerPayment;

import org.example.backend.salesinvoice.repo.SalesInvoiceRepository;
import org.example.backend.salesinvoice.repo.CustomerPaymentRepository;

import org.example.backend.salesinvoice.dto.customerpayment.CustomerPaymentRequest;
import org.example.backend.salesinvoice.dto.customerpayment.CustomerPaymentResponse;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerPaymentService {

    private final SalesInvoiceRepository salesInvoiceRepository;
    private final CustomerPaymentRepository customerPaymentRepository;

    // ==========================================
    // ADD PAYMENT TO AN EXISTING INVOICE
    // ==========================================

    public CustomerPaymentResponse addPayment(
            Long invoiceId,
            CustomerPaymentRequest request
    ) {

        // 1. FETCH INVOICE

        SalesInvoice invoice = salesInvoiceRepository.findById(invoiceId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Invoice not found")
                );

        // 2. CHECK INVOICE STATUS

        if ("CANCELLED".equalsIgnoreCase(invoice.getInvoiceStatus())) {
            throw new IllegalArgumentException(
                    "Cannot add payment to a cancelled invoice"
            );
        }

        // 3. VALIDATE PAYMENT AMOUNT

        if (request.getAmount() == null
                || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero"
            );
        }

        BigDecimal paymentAmount = request.getAmount()
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal balanceDue = invoice.getBalanceDue() != null
                ? invoice.getBalanceDue()
                : BigDecimal.ZERO;

        if (paymentAmount.compareTo(balanceDue) > 0) {
            throw new IllegalArgumentException(
                    "Payment cannot exceed the outstanding balance"
            );
        }

        if (balanceDue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "This invoice is already fully paid"
            );
        }

        // 4. VALIDATE PAYMENT METHOD

        if (request.getPaymentMethod() == null
                || request.getPaymentMethod().isBlank()) {

            throw new IllegalArgumentException(
                    "Payment method is required"
            );
        }

        String paymentMethod = request.getPaymentMethod()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!paymentMethod.equals("CASH")
                && !paymentMethod.equals("UPI")
                && !paymentMethod.equals("BANK_TRANSFER")) {

            throw new IllegalArgumentException(
                    "Payment method must be CASH, UPI or BANK_TRANSFER"
            );
        }

        // 5. CREATE PAYMENT

        CustomerPayment payment = new CustomerPayment();

        payment.setSalesInvoice(invoice);
        payment.setAmount(paymentAmount);

        payment.setPaymentDate(
                request.getPaymentDate() != null
                        ? request.getPaymentDate()
                        : LocalDate.now()
        );

        payment.setPaymentMethod(paymentMethod);

        payment.setTransactionReference(
                request.getTransactionReference()
        );

        payment.setNotes(request.getNotes());

        payment.setPaymentStatus("COMPLETED");

        CustomerPayment savedPayment =
                customerPaymentRepository.save(payment);

        // 6. UPDATE INVOICE PAYMENT SUMMARY

        BigDecimal previousPaid = invoice.getTotalPaid() != null
                ? invoice.getTotalPaid()
                : BigDecimal.ZERO;

        BigDecimal newTotalPaid = previousPaid
                .add(paymentAmount)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal newBalanceDue = balanceDue
                .subtract(paymentAmount)
                .setScale(2, RoundingMode.HALF_UP);

        invoice.setTotalPaid(newTotalPaid);
        invoice.setBalanceDue(newBalanceDue);

        if (newBalanceDue.compareTo(BigDecimal.ZERO) == 0) {
            invoice.setPaymentStatus("PAID");
        } else {
            invoice.setPaymentStatus("PARTIALLY_PAID");
        }

        salesInvoiceRepository.save(invoice);

        // 7. RETURN PAYMENT RESPONSE

        return mapToResponse(savedPayment);
    }

    // ==========================================
    // GET PAYMENT BY ID
    // ==========================================

    @Transactional(readOnly = true)
    public CustomerPaymentResponse getPaymentById(Long paymentId) {

        CustomerPayment payment = customerPaymentRepository
                .findById(paymentId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Payment not found")
                );

        return mapToResponse(payment);
    }

    // ==========================================
    // MAP ENTITY TO RESPONSE
    // ==========================================

    private CustomerPaymentResponse mapToResponse(
            CustomerPayment payment
    ) {

        CustomerPaymentResponse response =
                new CustomerPaymentResponse();

        response.setId(payment.getId());

        response.setSalesInvoiceId(
                payment.getSalesInvoice().getId()
        );

        response.setInvoiceNumber(
                payment.getSalesInvoice().getInvoiceNumber()
        );

        response.setAmount(payment.getAmount());

        response.setPaymentDate(payment.getPaymentDate());

        response.setPaymentMethod(payment.getPaymentMethod());

        response.setTransactionReference(
                payment.getTransactionReference()
        );

        response.setNotes(payment.getNotes());

        response.setPaymentStatus(payment.getPaymentStatus());

        response.setCreatedAt(payment.getCreatedAt());

        response.setUpdatedAt(payment.getUpdatedAt());

        return response;
    }
}
