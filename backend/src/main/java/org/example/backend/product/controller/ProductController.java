
        package org.example.backend.product.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import lombok.RequiredArgsConstructor;

import org.example.backend.product.dto.ProductRequest;
import org.example.backend.product.dto.ProductResponse;
import org.example.backend.product.service.ProductService;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import org.springframework.validation.annotation.Validated;

@RestController
@RequestMapping("/api/alanam-billing/products")
@RequiredArgsConstructor
@Validated
public class ProductController {

    private final ProductService productService;


    // ==========================================
    // CREATE PRODUCT
    // ADMIN
    // ==========================================

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @ModelAttribute ProductRequest request
    ) {

        ProductResponse response =
                productService.createProduct(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // ==========================================
    // ADMIN - GET ALL PRODUCTS
    // STATUS: ALL / ACTIVE / DISABLED
    // ==========================================

    @GetMapping
    public ResponseEntity<Page<ProductResponse>> getAllProducts(

            @RequestParam(defaultValue = "0")
            @Min(0) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100) int size,

            @RequestParam(defaultValue = "ALL")
            String status

    ) {

        return ResponseEntity.ok(
                productService.getAllProducts(
                        page,
                        size,
                        status
                )
        );
    }


    // ==========================================
    // GET PRODUCT BY ID
    // ADMIN
    // ==========================================

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                productService.getProductById(id)
        );
    }


    // ==========================================
    // ADMIN - GET PRODUCTS BY CATEGORY
    // STATUS: ALL / ACTIVE / DISABLED
    // ==========================================

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Page<ProductResponse>> getProductsByCategory(

            @PathVariable Long categoryId,

            @RequestParam(defaultValue = "0")
            @Min(0) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100) int size,

            @RequestParam(defaultValue = "ALL")
            String status

    ) {

        return ResponseEntity.ok(
                productService.getProductsByCategory(
                        categoryId,
                        page,
                        size,
                        status
                )
        );
    }


    // ==========================================
    // ADMIN - SEARCH PRODUCTS
    // NAME, SKU OR BRAND
    // STATUS: ALL / ACTIVE / DISABLED
    // ==========================================

    @GetMapping("/search")
    public ResponseEntity<Page<ProductResponse>> searchProducts(

            @RequestParam(defaultValue = "")
            String keyword,

            @RequestParam(defaultValue = "0")
            @Min(0) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100) int size,

            @RequestParam(defaultValue = "ALL")
            String status

    ) {

        return ResponseEntity.ok(
                productService.searchProducts(
                        keyword,
                        page,
                        size,
                        status
                )
        );
    }


    // ==========================================
    // PUBLIC WEBSITE - GET ACTIVE PRODUCTS
    // ==========================================

    @GetMapping("/public")
    public ResponseEntity<Page<ProductResponse>> getPublicProducts(

            @RequestParam(defaultValue = "0")
            @Min(0) int page,

            @RequestParam(defaultValue = "12")
            @Min(1) @Max(100) int size

    ) {

        return ResponseEntity.ok(
                productService.getPublicProducts(
                        page,
                        size
                )
        );
    }


    // ==========================================
    // PUBLIC WEBSITE - GET ACTIVE PRODUCTS
    // BY CATEGORY
    // ==========================================

    @GetMapping("/public/category/{categoryId}")
    public ResponseEntity<Page<ProductResponse>> getPublicProductsByCategory(

            @PathVariable Long categoryId,

            @RequestParam(defaultValue = "0")
            @Min(0) int page,

            @RequestParam(defaultValue = "12")
            @Min(1) @Max(100) int size

    ) {

        return ResponseEntity.ok(
                productService.getPublicProductsByCategory(
                        categoryId,
                        page,
                        size
                )
        );
    }


    // ==========================================
    // PUBLIC WEBSITE - SEARCH ACTIVE PRODUCTS
    // ==========================================

    @GetMapping("/public/search")
    public ResponseEntity<Page<ProductResponse>> searchPublicProducts(

            @RequestParam(defaultValue = "")
            String keyword,

            @RequestParam(defaultValue = "0")
            @Min(0) int page,

            @RequestParam(defaultValue = "12")
            @Min(1) @Max(100) int size

    ) {

        return ResponseEntity.ok(
                productService.searchPublicProducts(
                        keyword,
                        page,
                        size
                )
        );
    }


    // ==========================================
    // UPDATE PRODUCT
    // ADMIN
    // ==========================================

    @PutMapping(
            value = "/{id}",
            consumes = "multipart/form-data"
    )
    public ResponseEntity<ProductResponse> updateProduct(

            @PathVariable Long id,

            @Valid @ModelAttribute ProductRequest request

    ) {

        return ResponseEntity.ok(
                productService.updateProduct(id, request)
        );
    }


    // ==========================================
    // TOGGLE PRODUCT STATUS
    // ADMIN
    // ==========================================

    @PatchMapping("/{id}/toggle-status")
    public ResponseEntity<ProductResponse> toggleProductStatus(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                productService.toggleProductStatus(id)
        );
    }


    // ==========================================
    // DELETE INDIVIDUAL PRODUCT IMAGE
    // imageType: main, sub1, sub2
    // ADMIN
    // ==========================================

    @DeleteMapping("/{id}/images/{imageType}")
    public ResponseEntity<ProductResponse> deleteProductImage(

            @PathVariable Long id,

            @PathVariable String imageType

    ) {

        return ResponseEntity.ok(
                productService.deleteProductImage(
                        id,
                        imageType
                )
        );
    }
}
