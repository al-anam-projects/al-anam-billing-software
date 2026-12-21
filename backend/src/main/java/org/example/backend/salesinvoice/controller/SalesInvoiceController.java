
package org.example.backend.salesinvoice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import org.example.backend.salesinvoice.service.SalesInvoiceService;
import org.example.backend.salesinvoice.dto.salesinvoice.SalesInvoiceRequest;
import org.example.backend.salesinvoice.dto.salesinvoice.SalesInvoiceResponse;

@RestController
@RequestMapping("/api/alanam-billing/sales-invoices")

@RequiredArgsConstructor

public class SalesInvoiceController {

    private final SalesInvoiceService salesInvoiceService;

    // CREATE INVOICE

    @PostMapping
    public ResponseEntity<SalesInvoiceResponse> createInvoice(
            @Valid @RequestBody SalesInvoiceRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(salesInvoiceService.createInvoice(request));
    }

    // GET INVOICE BY ID

    @GetMapping("/{invoiceId}")
    public ResponseEntity<SalesInvoiceResponse> getInvoiceById(
            @PathVariable Long invoiceId
    ) {
        return ResponseEntity.ok(
                salesInvoiceService.getInvoiceById(invoiceId)
        );
    }
}
