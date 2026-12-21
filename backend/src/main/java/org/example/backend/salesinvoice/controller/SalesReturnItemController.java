
package org.example.backend.salesinvoice.controller;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import org.example.backend.salesinvoice.service.SalesReturnItemService;
import org.example.backend.salesinvoice.dto.salesreturnitem.SalesReturnItemResponse;

import java.util.List;

@RestController
@RequestMapping("/api/alanam-billing/sales-return-items")

@RequiredArgsConstructor

public class SalesReturnItemController {

    private final SalesReturnItemService salesReturnItemService;

    // GET ALL ITEMS BY RETURN ID

    @GetMapping("/return/{returnId}")
    public ResponseEntity<List<SalesReturnItemResponse>> getItemsByReturnId(
            @PathVariable Long returnId
    ) {
        return ResponseEntity.ok(
                salesReturnItemService.getItemsByReturnId(returnId)
        );
    }

    // GET SINGLE RETURN ITEM

    @GetMapping("/return/{returnId}/item/{itemId}")
    public ResponseEntity<SalesReturnItemResponse> getReturnItemById(
            @PathVariable Long returnId,
            @PathVariable Long itemId
    ) {
        return ResponseEntity.ok(
                salesReturnItemService.getReturnItemById(
                        returnId,
                        itemId
                )
        );
    }
}
