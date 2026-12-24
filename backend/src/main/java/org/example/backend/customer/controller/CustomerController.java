
package org.example.backend.customer.controller;

import org.example.backend.customer.dto.CustomerRequest;
import org.example.backend.customer.dto.CustomerResponse;
import org.example.backend.customer.dto.CustomerUpdateRequest;
import org.example.backend.customer.service.CustomerService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alanam-billing/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // CREATE CUSTOMER
    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(
            @Valid @RequestBody CustomerRequest request
    ) {

        CustomerResponse response =
                customerService.createCustomer(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET ALL ACTIVE CUSTOMERS
    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {

        return ResponseEntity.ok(
                customerService.getAllCustomers()
        );
    }

    // SEARCH CUSTOMER BY SHOP NAME OR PHONE NUMBER
    @GetMapping("/search")
    public ResponseEntity<List<CustomerResponse>> searchCustomers(
            @RequestParam String keyword
    ) {

        return ResponseEntity.ok(
                customerService.searchCustomers(keyword)
        );
    }

    // GET CUSTOMER BY ID
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                customerService.getCustomerById(id)
        );
    }

    // UPDATE CUSTOMER
    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerUpdateRequest request
    ) {

        return ResponseEntity.ok(
                customerService.updateCustomer(id, request)
        );
    }

    // ACTIVATE / DEACTIVATE CUSTOMER
    @PatchMapping("/{id}/toggle-status")
    public ResponseEntity<CustomerResponse> toggleCustomerStatus(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                customerService.toggleCustomerStatus(id)
        );
    }
}
