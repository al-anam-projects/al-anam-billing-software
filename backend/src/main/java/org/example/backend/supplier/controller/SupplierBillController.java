
package org.example.backend.supplier.controller;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;


import org.example.backend.supplier.dto.SupplierBill.SupplierBillRequest;
import org.example.backend.supplier.dto.SupplierBill.SupplierBillResponse;
import org.example.backend.supplier.service.SupplierBillService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supplier-bills")
@RequiredArgsConstructor
public class SupplierBillController {

    private final SupplierBillService supplierBillService;

    // CREATE SUPPLIER BILL
    @PostMapping
    public ResponseEntity<SupplierBillResponse> createSupplierBill(
            @Valid @RequestBody SupplierBillRequest request) {

        SupplierBillResponse response =
                supplierBillService.createSupplierBill(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET ALL SUPPLIER BILLS
    @GetMapping
    public ResponseEntity<List<SupplierBillResponse>> getAllSupplierBills() {

        return ResponseEntity.ok(
                supplierBillService.getAllSupplierBills()
        );
    }

    // GET SUPPLIER BILL BY ID
    @GetMapping("/{id}")
    public ResponseEntity<SupplierBillResponse> getSupplierBillById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                supplierBillService.getSupplierBillById(id)
        );
    }

    // GET BILLS BY SUPPLIER ID
    @GetMapping("/supplier/{supplierId}")
    public ResponseEntity<List<SupplierBillResponse>> getBillsBySupplier(
            @PathVariable Long supplierId) {

        return ResponseEntity.ok(
                supplierBillService.getBillsBySupplier(supplierId)
        );
    }

    // UPDATE SUPPLIER BILL
    @PutMapping("/{id}")
    public ResponseEntity<SupplierBillResponse> updateSupplierBill(
            @PathVariable Long id,
            @Valid @RequestBody SupplierBillRequest request) {

        return ResponseEntity.ok(
                supplierBillService.updateSupplierBill(id, request)
        );
    }

    // DELETE SUPPLIER BILL
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSupplierBill(
            @PathVariable Long id) {

        supplierBillService.deleteSupplierBill(id);

        return ResponseEntity.noContent().build();
    }
}
