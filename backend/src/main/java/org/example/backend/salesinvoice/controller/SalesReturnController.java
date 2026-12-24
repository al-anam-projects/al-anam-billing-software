
package org.example.backend.salesinvoice.controller;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.example.backend.salesinvoice.service.SalesReturnService;
import org.example.backend.salesinvoice.dto.salesreturn.SalesReturnRequest;
import org.example.backend.salesinvoice.dto.salesreturn.SalesReturnResponse;

import java.util.List;

@RestController
@RequestMapping("/api/alanam-billing/sales-returns")
@RequiredArgsConstructor
public class SalesReturnController {

    private final SalesReturnService salesReturnService;

    // CREATE SALES RETURN
    @PostMapping
    public ResponseEntity<SalesReturnResponse> createReturn(
            @Valid @RequestBody SalesReturnRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(salesReturnService.createReturn(request));
    }

    // GET ALL SALES RETURNS
    @GetMapping
    public ResponseEntity<List<SalesReturnResponse>> getAllReturns() {
        return ResponseEntity.ok(
                salesReturnService.getAllReturns()
        );
    }

    // GET RETURN BY ID
    @GetMapping("/{returnId}")
    public ResponseEntity<SalesReturnResponse> getReturnById(
            @PathVariable Long returnId
    ) {
        return ResponseEntity.ok(
                salesReturnService.getReturnById(returnId)
        );
    }

    // GET RETURNS BY ORIGINAL INVOICE ID
    @GetMapping("/invoice/{invoiceId}")
    public ResponseEntity<List<SalesReturnResponse>> getReturnsByInvoiceId(
            @PathVariable Long invoiceId
    ) {
        return ResponseEntity.ok(
                salesReturnService.getReturnsByInvoiceId(invoiceId)
        );
    }
}
