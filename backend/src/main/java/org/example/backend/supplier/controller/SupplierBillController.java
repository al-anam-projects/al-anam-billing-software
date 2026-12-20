
package org.example.backend.supplier.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.example.backend.supplier.dto.SupplierBill.SupplierBillRequest;
import org.example.backend.supplier.dto.SupplierBill.SupplierBillUpdateRequest;
import org.example.backend.supplier.dto.SupplierBill.SupplierBillResponse;
import org.example.backend.supplier.service.SupplierBillService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/supplier-bills")
@RequiredArgsConstructor
@Validated
public class SupplierBillController {

    private final SupplierBillService supplierBillService;


    // CREATE SUPPLIER BILL
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<SupplierBillResponse> createSupplierBill(
            @Valid @ModelAttribute SupplierBillRequest request) {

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


    // UPDATE BILL DETAILS ONLY
    // Existing image remains unchanged
    @PutMapping("/{id}")
    public ResponseEntity<SupplierBillResponse> updateSupplierBill(
            @PathVariable Long id,
            @Valid @RequestBody SupplierBillUpdateRequest request) {

        SupplierBillResponse response =
                supplierBillService.updateSupplierBill(id, request);

        return ResponseEntity.ok(response);
    }


    // UPLOAD OR REPLACE BILL IMAGE / PDF
    @PatchMapping(
            value = "/{id}/image",
            consumes = "multipart/form-data"
    )
    public ResponseEntity<SupplierBillResponse> updateSupplierBillImage(
            @PathVariable Long id,
            @RequestParam("billFile") MultipartFile billFile) {

        SupplierBillResponse response =
                supplierBillService.updateSupplierBillImage(
                        id,
                        billFile
                );

        return ResponseEntity.ok(response);
    }


    // DELETE ENTIRE SUPPLIER BILL
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSupplierBill(
            @PathVariable Long id) {

        supplierBillService.deleteSupplierBill(id);

        return ResponseEntity.noContent().build();
    }
}
