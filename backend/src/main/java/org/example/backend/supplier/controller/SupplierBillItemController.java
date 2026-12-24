
package org.example.backend.supplier.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.example.backend.supplier.dto.SupllierBillItem.SupplierBillItemRequest;
import org.example.backend.supplier.dto.SupllierBillItem.SupplierBillItemResponse;
import org.example.backend.supplier.service.SupplierBillItemService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alanam-billing/supplier-bills")
@RequiredArgsConstructor
public class SupplierBillItemController {

    private final SupplierBillItemService supplierBillItemService;


    // ADD ITEM TO SUPPLIER BILL
    @PostMapping("/{billId}/items")
    public ResponseEntity<SupplierBillItemResponse> addSupplierBillItem(
            @PathVariable Long billId,
            @Valid @RequestBody SupplierBillItemRequest request) {

        SupplierBillItemResponse response =
                supplierBillItemService.addSupplierBillItem(
                        billId,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // GET ALL ITEMS OF A SUPPLIER BILL
    @GetMapping("/{billId}/items")
    public ResponseEntity<List<SupplierBillItemResponse>> getItemsByBillId(
            @PathVariable Long billId) {

        return ResponseEntity.ok(
                supplierBillItemService.getItemsByBillId(billId)
        );
    }


    // GET ITEM BY ID
    @GetMapping("/items/{itemId}")
    public ResponseEntity<SupplierBillItemResponse> getItemById(
            @PathVariable Long itemId) {

        return ResponseEntity.ok(
                supplierBillItemService.getSupplierBillItemById(itemId)
        );
    }


    // UPDATE ITEM
    @PutMapping("/items/{itemId}")
    public ResponseEntity<SupplierBillItemResponse> updateSupplierBillItem(
            @PathVariable Long itemId,
            @Valid @RequestBody SupplierBillItemRequest request) {

        return ResponseEntity.ok(
                supplierBillItemService.updateSupplierBillItem(
                        itemId,
                        request
                )
        );
    }


    // DELETE ITEM
    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<Void> deleteSupplierBillItem(
            @PathVariable Long itemId) {

        supplierBillItemService.deleteSupplierBillItem(itemId);

        return ResponseEntity.noContent().build();
    }
}
