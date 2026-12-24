
package org.example.backend.salesinvoice.controller;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.example.backend.salesinvoice.service.SalesInvoiceService;

import org.example.backend.salesinvoice.dto.salesinvoice.SalesInvoiceRequest;
import org.example.backend.salesinvoice.dto.salesinvoice.SalesInvoiceResponse;

import java.util.List;

@RestController
@RequestMapping("/api/alanam-billing/sales-invoices")
@RequiredArgsConstructor
public class SalesInvoiceController {

    private final SalesInvoiceService salesInvoiceService;

    // ==========================================
    // CREATE SALES INVOICE
    // POST /api/alanam-billing/sales-invoices
    // ==========================================

    @PostMapping
    public ResponseEntity<SalesInvoiceResponse> createInvoice(
            @Valid @RequestBody SalesInvoiceRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(salesInvoiceService.createInvoice(request));
    }

    // ==========================================
    // GET ALL SALES INVOICES
    // GET /api/alanam-billing/sales-invoices
    // ==========================================

    @GetMapping
    public ResponseEntity<List<SalesInvoiceResponse>> getAllInvoices() {

        return ResponseEntity.ok(
                salesInvoiceService.getAllInvoices()
        );
    }

    // ==========================================
    // GET SALES INVOICE BY ID
    // GET /api/alanam-billing/sales-invoices/{invoiceId}
    // ==========================================

    @GetMapping("/{invoiceId}")
    public ResponseEntity<SalesInvoiceResponse> getInvoiceById(
            @PathVariable Long invoiceId
    ) {

        return ResponseEntity.ok(
                salesInvoiceService.getInvoiceById(invoiceId)
        );
    }
}
