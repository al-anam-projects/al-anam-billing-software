
package org.example.backend.salesinvoice.controller;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.example.backend.salesinvoice.service.SalesInvoiceItemService;

import org.example.backend.salesinvoice.dto.salesinvoiceitem.SalesInvoiceItemResponse;

import java.util.List;

@RestController
@RequestMapping("/api/alanam-billing/sales-invoice-items")
@RequiredArgsConstructor
public class SalesInvoiceItemController {

    private final SalesInvoiceItemService salesInvoiceItemService;


    // ==========================================
    // GET ALL ITEMS BY INVOICE ID
    // ==========================================

    @GetMapping("/invoice/{invoiceId}")
    public ResponseEntity<List<SalesInvoiceItemResponse>> getItemsByInvoiceId(
            @PathVariable Long invoiceId
    ) {

        return ResponseEntity.ok(
                salesInvoiceItemService.getItemsByInvoiceId(invoiceId)
        );
    }


    // ==========================================
    // GET SINGLE ITEM BY INVOICE ID AND ITEM ID
    // ==========================================

    @GetMapping("/invoice/{invoiceId}/item/{itemId}")
    public ResponseEntity<SalesInvoiceItemResponse> getInvoiceItemById(
            @PathVariable Long invoiceId,
            @PathVariable Long itemId
    ) {

        return ResponseEntity.ok(
                salesInvoiceItemService.getInvoiceItemById(
                        invoiceId,
                        itemId
                )
        );
    }
}
