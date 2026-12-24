
        package org.example.backend.supplier.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.example.backend.supplier.dto.SupplierBill.SupplierBillRequest;
import org.example.backend.supplier.dto.SupplierBill.SupplierBillUpdateRequest;
import org.example.backend.supplier.dto.SupplierBill.SupplierBillResponse;

import org.example.backend.supplier.service.SupplierBillService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/alanam-billing/supplier-bills")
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


    // GET ALL SUPPLIER BILLS WITH PAGINATION
    @GetMapping
    public ResponseEntity<Page<SupplierBillResponse>> getAllSupplierBills(

            @PageableDefault(
                    size = 10,
                    sort = "purchaseDate",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable) {

        return ResponseEntity.ok(
                supplierBillService.getAllSupplierBills(pageable)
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


    // GET BILLS BY SUPPLIER ID WITH PAGINATION
    @GetMapping("/supplier/{supplierId}")
    public ResponseEntity<Page<SupplierBillResponse>> getBillsBySupplier(

            @PathVariable Long supplierId,

            @PageableDefault(
                    size = 10,
                    sort = "purchaseDate",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable) {

        return ResponseEntity.ok(
                supplierBillService.getBillsBySupplier(
                        supplierId,
                        pageable
                )
        );
    }


    // SEARCH BILLS BY INVOICE NUMBER WITH PAGINATION
    @GetMapping("/search")
    public ResponseEntity<Page<SupplierBillResponse>> searchSupplierBills(

            @RequestParam String invoiceNumber,

            @PageableDefault(
                    size = 10,
                    sort = "purchaseDate",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable) {

        return ResponseEntity.ok(
                supplierBillService.searchSupplierBills(
                        invoiceNumber,
                        pageable
                )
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
