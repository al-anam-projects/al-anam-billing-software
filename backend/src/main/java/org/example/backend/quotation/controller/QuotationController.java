
package org.example.backend.quotation.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.example.backend.quotation.dto.quotation.QuotationRequest;
import org.example.backend.quotation.dto.quotation.QuotationResponse;
import org.example.backend.quotation.service.QuotationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@RequestMapping("/api/alanam-billing/quotations")
@RequiredArgsConstructor
public class QuotationController {

    private final QuotationService quotationService;

    // CREATE QUOTATION
    // POST /api/alanam-billing/quotations
    @PostMapping
    public ResponseEntity<QuotationResponse> createQuotation(
            @Valid @RequestBody QuotationRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(quotationService.createQuotation(request));
    }

    // GET ALL QUOTATIONS
    // GET /api/alanam-billing/quotations
    @GetMapping
    public ResponseEntity<List<QuotationResponse>> getAllQuotations() {
        return ResponseEntity.ok(
                quotationService.getAllQuotations()
        );
    }

    // GET QUOTATION BY ID
    // GET /api/alanam-billing/quotations/{quotationId}
    @GetMapping("/{quotationId}")
    public ResponseEntity<QuotationResponse> getQuotationById(
            @PathVariable Long quotationId
    ) {
        return ResponseEntity.ok(
                quotationService.getQuotationById(quotationId)
        );
    }
}
