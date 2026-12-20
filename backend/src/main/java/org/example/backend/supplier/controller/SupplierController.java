
package org.example.backend.supplier.controller;

import org.example.backend.supplier.dto.Supplier.SupplierRequest;
import org.example.backend.supplier.dto.Supplier.SupplierResponse;
import org.example.backend.supplier.service.SupplierService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    // CREATE SUPPLIER
    @PostMapping
    public ResponseEntity<SupplierResponse> createSupplier(
            @Valid @RequestBody SupplierRequest request) {

        SupplierResponse response =
                supplierService.createSupplier(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET ALL ACTIVE SUPPLIERS
    @GetMapping
    public ResponseEntity<List<SupplierResponse>> getAllSuppliers() {

        return ResponseEntity.ok(
                supplierService.getAllSuppliers()
        );
    }

    // GET SUPPLIER BY ID
    @GetMapping("/{id}")
    public ResponseEntity<SupplierResponse> getSupplierById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                supplierService.getSupplierById(id)
        );
    }

    // SEARCH SUPPLIERS BY NAME OR PHONE
    @GetMapping("/search")
    public ResponseEntity<List<SupplierResponse>> searchSuppliers(
            @RequestParam String keyword) {

        return ResponseEntity.ok(
                supplierService.searchSuppliers(keyword)
        );
    }

    // UPDATE SUPPLIER
    @PutMapping("/{id}")
    public ResponseEntity<SupplierResponse> updateSupplier(
            @PathVariable Long id,
            @Valid @RequestBody SupplierRequest request) {

        return ResponseEntity.ok(
                supplierService.updateSupplier(id, request)
        );
    }

    // TOGGLE SUPPLIER STATUS
    @PatchMapping("/{id}/toggle-status")
    public ResponseEntity<String> toggleSupplierStatus(
            @PathVariable Long id) {

        supplierService.toggleSupplierStatus(id);

        return ResponseEntity.ok("Supplier status updated successfully");
    }
}
