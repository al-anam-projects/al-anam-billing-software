package org.example.backend.customer.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.example.backend.customer.dto.CustomerRequest;
import org.example.backend.customer.dto.CustomerUpdateRequest;
import org.example.backend.customer.dto.CustomerResponse;

import org.example.backend.customer.service.CustomerService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    // CREATE CUSTOMER
    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(
            @Valid @RequestBody CustomerRequest request) {

        CustomerResponse response =
                customerService.createCustomer(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET ALL ACTIVE CUSTOMERS
    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {

        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    // GET CUSTOMER BY ID
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(
            @PathVariable Long id) {

        return ResponseEntity.ok(customerService.getCustomerById(id));
    }

    // SEARCH CUSTOMERS
    @GetMapping("/search")
    public ResponseEntity<List<CustomerResponse>> searchCustomers(
            @RequestParam String keyword) {

        return ResponseEntity.ok(
                customerService.searchCustomers(keyword)
        );
    }

    // UPDATE CUSTOMER
    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerUpdateRequest request) {

        return ResponseEntity.ok(
                customerService.updateCustomer(id, request)
        );
    }

    // TOGGLE CUSTOMER STATUS
    @PatchMapping("/{id}/toggle-status")
    public ResponseEntity<CustomerResponse> toggleCustomerStatus(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                customerService.toggleCustomerStatus(id)
        );
    }
}