
package org.example.backend.product.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.example.backend.product.dto.ProductSpecificationRequest;
import org.example.backend.product.dto.ProductSpecificationResponse;
import org.example.backend.product.service.ProductSpecificationService;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductSpecificationController {

    private final ProductSpecificationService specificationService;

    // ADD SPECIFICATION
    @PostMapping("/{productId}/specifications")
    public ResponseEntity<ProductSpecificationResponse> addSpecification(
            @PathVariable Long productId,
            @Valid @RequestBody ProductSpecificationRequest request
    ) {

        ProductSpecificationResponse response =
                specificationService.addSpecification(productId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET ALL SPECIFICATIONS
    @GetMapping("/{productId}/specifications")
    public ResponseEntity<List<ProductSpecificationResponse>> getSpecifications(
            @PathVariable Long productId
    ) {

        return ResponseEntity.ok(
                specificationService.getSpecifications(productId)
        );
    }

    // GET SPECIFICATION BY ID
    @GetMapping("/{productId}/specifications/{specificationId}")
    public ResponseEntity<ProductSpecificationResponse> getSpecificationById(
            @PathVariable Long productId,
            @PathVariable Long specificationId
    ) {

        return ResponseEntity.ok(
                specificationService.getSpecificationById(
                        productId,
                        specificationId
                )
        );
    }

    // UPDATE SPECIFICATION
    @PutMapping("/{productId}/specifications/{specificationId}")
    public ResponseEntity<ProductSpecificationResponse> updateSpecification(
            @PathVariable Long productId,
            @PathVariable Long specificationId,
            @Valid @RequestBody ProductSpecificationRequest request
    ) {

        return ResponseEntity.ok(
                specificationService.updateSpecification(
                        productId,
                        specificationId,
                        request
                )
        );
    }

    // DELETE SPECIFICATION
    @DeleteMapping("/{productId}/specifications/{specificationId}")
    public ResponseEntity<Void> deleteSpecification(
            @PathVariable Long productId,
            @PathVariable Long specificationId
    ) {

        specificationService.deleteSpecification(
                productId,
                specificationId
        );

        return ResponseEntity.noContent().build();
    }
}
