package org.example.backend.salesinvoice.controller;

import lombok.RequiredArgsConstructor;

import org.example.backend.salesinvoice.dto.customerpayment.CustomerPaymentRequest;
import org.example.backend.salesinvoice.dto.customerpayment.CustomerPaymentResponse;
import org.example.backend.salesinvoice.service.CustomerPaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/alanam-billing/customer-payments")
@RequiredArgsConstructor
public class CustomerPaymentController {

    private final CustomerPaymentService customerPaymentService;

    // ADD PAYMENT
    @PostMapping("/invoice/{invoiceId}")
    public ResponseEntity<CustomerPaymentResponse> addPayment(
            @PathVariable Long invoiceId,
            @Valid @RequestBody CustomerPaymentRequest request
    ) {

        CustomerPaymentResponse response =
                customerPaymentService.addPayment(invoiceId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET ALL PAYMENTS
    @GetMapping
    public ResponseEntity<List<CustomerPaymentResponse>> getAllPayments() {

        return ResponseEntity.ok(
                customerPaymentService.getAllPayments()
        );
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