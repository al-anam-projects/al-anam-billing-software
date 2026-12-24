
package org.example.backend.paymentreport.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.example.backend.paymentreport.service.PaymentReportService;

import org.example.backend.paymentreport.dto.PaymentSummaryResponse;
import org.example.backend.paymentreport.dto.BillWisePaymentResponse;
import org.example.backend.paymentreport.dto.PaymentHistoryResponse;
import org.example.backend.paymentreport.dto.PaymentMethodWiseResponse;
import org.example.backend.paymentreport.dto.CustomerWisePaymentResponse;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/alanam-billing/reports/payments")
public class PaymentReportController {

    private final PaymentReportService paymentReportService;

    // 1. PAYMENT SUMMARY
    @GetMapping("/summary")
    public ResponseEntity<PaymentSummaryResponse> getPaymentSummary() {

        return ResponseEntity.ok(
                paymentReportService.getPaymentSummary()
        );
    }

    // 2. BILL-WISE PAYMENTS
    @GetMapping("/bill-wise")
    public ResponseEntity<List<BillWisePaymentResponse>> getBillWisePayments() {

        return ResponseEntity.ok(
                paymentReportService.getBillWisePayments()
        );
    }

    // 3. PAYMENT HISTORY
    @GetMapping("/history")
    public ResponseEntity<List<PaymentHistoryResponse>> getPaymentHistory() {

        return ResponseEntity.ok(
                paymentReportService.getPaymentHistory()
        );
    }

    // 4. PAYMENT METHOD-WISE
    @GetMapping("/method-wise")
    public ResponseEntity<List<PaymentMethodWiseResponse>> getPaymentMethodWiseReport() {

        return ResponseEntity.ok(
                paymentReportService.getPaymentMethodWiseReport()
        );
    }

    // 5. CUSTOMER-WISE
    @GetMapping("/customer-wise")
    public ResponseEntity<List<CustomerWisePaymentResponse>> getCustomerWisePayments() {

        return ResponseEntity.ok(
                paymentReportService.getCustomerWisePayments()
        );
    }
}
