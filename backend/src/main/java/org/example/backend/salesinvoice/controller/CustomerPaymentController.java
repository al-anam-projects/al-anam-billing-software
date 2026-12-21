
package org.example.backend.salesinvoice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import org.example.backend.salesinvoice.service.CustomerPaymentService;
import org.example.backend.salesinvoice.dto.customerpayment.CustomerPaymentRequest;
import org.example.backend.salesinvoice.dto.customerpayment.CustomerPaymentResponse;

@RestController
@RequestMapping("/api/alanam-billing/customer-payments")

@RequiredArgsConstructor

public class CustomerPaymentController {

    private final CustomerPaymentService customerPaymentService;

    // ADD PAYMENT TO INVOICE

    @PostMapping("/invoice/{invoiceId}")
    public ResponseEntity<CustomerPaymentResponse> addPayment(
            @PathVariable Long invoiceId,
            @Valid @RequestBody CustomerPaymentRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(customerPaymentService.addPayment(invoiceId, request));
    }

    // GET PAYMENT BY ID

    @GetMapping("/{paymentId}")
    public ResponseEntity<CustomerPaymentResponse> getPaymentById(
            @PathVariable Long paymentId
    ) {
        return ResponseEntity.ok(
                customerPaymentService.getPaymentById(paymentId)
        );
    }
}
