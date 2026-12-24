
package org.example.backend.salesinvoice.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

import org.example.backend.salesinvoice.dto.customerpayment.CustomerPaymentRequest;
import org.example.backend.salesinvoice.dto.customerpayment.CustomerPaymentResponse;

import org.example.backend.salesinvoice.entity.CustomerPayment;
import org.example.backend.salesinvoice.entity.SalesInvoice;

import org.example.backend.salesinvoice.repo.CustomerPaymentRepository;
import org.example.backend.salesinvoice.repo.SalesInvoiceRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerPaymentService {

    private final CustomerPaymentRepository customerPaymentRepository;
    private final SalesInvoiceRepository salesInvoiceRepository;

    private static final BigDecimal ZERO =
            BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    // ==========================================
    // ADD PAYMENT
    // ==========================================

    @Transactional
    public CustomerPaymentResponse addPayment(
            Long invoiceId,
            CustomerPaymentRequest request
    ) {

        if (invoiceId == null) {
            throw new IllegalArgumentException("Invoice ID is required");
        }

        if (request == null) {
            throw new IllegalArgumentException("Payment request is required");
        }

        // ==========================================
        // 1. FIND AND LOCK INVOICE
        // ==========================================

        SalesInvoice invoice = salesInvoiceRepository
                .findByIdForUpdate(invoiceId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Sales invoice not found")
                );

        // ==========================================
        // 2. CHECK INVOICE STATUS
        // ==========================================

        if ("CANCELLED".equalsIgnoreCase(invoice.getInvoiceStatus())) {
            throw new IllegalArgumentException(
                    "Cannot add payment to a cancelled invoice"
            );
        }

        // ==========================================
        // 3. VALIDATE PAYMENT AMOUNT
        // ==========================================

        BigDecimal amount = request.getAmount();

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero"
            );
        }

        amount = amount.setScale(2, RoundingMode.HALF_UP);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero"
            );
        }

        // ==========================================
        // 4. GET ADJUSTED INVOICE TOTAL
        // ==========================================

        // Use adjustedGrandTotal because sales returns
        // reduce the amount payable by the customer.

        BigDecimal adjustedGrandTotal = invoice.getAdjustedGrandTotal() != null
                ? invoice.getAdjustedGrandTotal()
                : invoice.getGrandTotal();

        adjustedGrandTotal = safeAmount(adjustedGrandTotal);

        if (adjustedGrandTotal.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException(
                    "Adjusted invoice total cannot be negative"
            );
        }

        // ==========================================
        // 5. GET TOTAL PAID
        // ==========================================

        BigDecimal totalPaid = safeAmount(invoice.getTotalPaid());

        // ==========================================
        // 6. CALCULATE REMAINING BALANCE
        // ==========================================

        BigDecimal balanceDue = adjustedGrandTotal
                .subtract(totalPaid)
                .setScale(2, RoundingMode.HALF_UP);

        if (balanceDue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "No outstanding balance is available for this invoice"
            );
        }

        // ==========================================
        // 7. PREVENT EXCESS PAYMENT
        // ==========================================

        if (amount.compareTo(balanceDue) > 0) {
            throw new IllegalArgumentException(
                    "Payment amount cannot exceed the remaining balance. "
                            + "Remaining balance: " + balanceDue
            );
        }

        // ==========================================
        // 8. VALIDATE PAYMENT METHOD
        // ==========================================

        String paymentMethod = request.getPaymentMethod();

        if (paymentMethod == null || paymentMethod.isBlank()) {
            throw new IllegalArgumentException(
                    "Payment method is required"
            );
        }

        paymentMethod = paymentMethod.trim().toUpperCase();

        if (!paymentMethod.equals("CASH")
                && !paymentMethod.equals("UPI")
                && !paymentMethod.equals("BANK_TRANSFER")) {

            throw new IllegalArgumentException(
                    "Invalid payment method. Use CASH, UPI or BANK_TRANSFER"
            );
        }

        // ==========================================
        // 9. CREATE PAYMENT TRANSACTION
        // ==========================================

        CustomerPayment payment = new CustomerPayment();

        payment.setSalesInvoice(invoice);
        payment.setAmount(amount);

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

        // ==========================================
        // 10. SAVE PAYMENT
        // ==========================================

        CustomerPayment savedPayment =
                customerPaymentRepository.save(payment);

        // ==========================================
        // 11. UPDATE INVOICE PAYMENT SUMMARY
        // ==========================================

        BigDecimal updatedTotalPaid = totalPaid
                .add(amount)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal updatedBalanceDue = adjustedGrandTotal
                .subtract(updatedTotalPaid)
                .setScale(2, RoundingMode.HALF_UP);

        invoice.setTotalPaid(updatedTotalPaid);
        invoice.setBalanceDue(updatedBalanceDue);

        // ==========================================
        // 12. UPDATE PAYMENT STATUS
        // ==========================================

        if (updatedBalanceDue.compareTo(BigDecimal.ZERO) == 0) {

            invoice.setPaymentStatus("PAID");

        } else if (updatedTotalPaid.compareTo(BigDecimal.ZERO) > 0) {

            invoice.setPaymentStatus("PARTIALLY_PAID");

        } else {

            invoice.setPaymentStatus("UNPAID");
        }

        salesInvoiceRepository.save(invoice);

        // ==========================================
        // 13. RETURN PAYMENT RESPONSE
        // ==========================================

        return mapToResponse(savedPayment);
    }

    // ==========================================
    // GET ALL PAYMENTS
    // ==========================================

    @Transactional(readOnly = true)
    public List<CustomerPaymentResponse> getAllPayments() {

        return customerPaymentRepository
                .findAllByOrderByPaymentDateDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ==========================================
    // GET PAYMENT BY ID
    // ==========================================

    @Transactional(readOnly = true)
    public CustomerPaymentResponse getPaymentById(Long paymentId) {

        if (paymentId == null) {
            throw new IllegalArgumentException(
                    "Payment ID is required"
            );
        }

        CustomerPayment payment = customerPaymentRepository
                .findById(paymentId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Customer payment not found"
                        )
                );

        return mapToResponse(payment);
    }

    // ==========================================
    // SAFE BIG DECIMAL
    // ==========================================

    private BigDecimal safeAmount(BigDecimal amount) {

        if (amount == null) {
            return ZERO;
        }

        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    // ==========================================
    // MAP ENTITY TO RESPONSE DTO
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

        // Customer name
        response.setCustomerName(
                payment.getSalesInvoice().getCustomer() != null
                        ? payment.getSalesInvoice()
                        .getCustomer()
                        .getShopName()
                        : null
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
