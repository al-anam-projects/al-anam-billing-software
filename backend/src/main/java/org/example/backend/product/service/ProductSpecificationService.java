
package org.example.backend.product.service;

import lombok.RequiredArgsConstructor;

import org.example.backend.product.repo.ProductRepository;
import org.example.backend.product.repo.ProductSpecificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.example.backend.product.dto.ProductSpecificationRequest;
import org.example.backend.product.dto.ProductSpecificationResponse;

import org.example.backend.product.entity.Product;
import org.example.backend.product.entity.ProductSpecification;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductSpecificationService {

    private final ProductRepository productRepository;

    private final ProductSpecificationRepository specificationRepository;

    // ADD SPECIFICATION
    public ProductSpecificationResponse addSpecification(
            Long productId,
            ProductSpecificationRequest request
    ) {

        Product product = getProduct(productId);

        String specKey = normalizeKey(request.getSpecKey());

        String specValue = normalizeValue(request.getSpecValue());

        if (specificationRepository.existsByProductIdAndSpecKeyIgnoreCase(
                productId,
                specKey
        )) {
            throw new IllegalArgumentException(
                    "Specification key already exists for this product"
            );
        }

        ProductSpecification specification = new ProductSpecification();

        specification.setProduct(product);
        specification.setSpecKey(specKey);
        specification.setSpecValue(specValue);

        ProductSpecification saved =
                specificationRepository.save(specification);

        return mapToResponse(saved);
    }

    // GET ALL SPECIFICATIONS
    @Transactional(readOnly = true)
    public List<ProductSpecificationResponse> getSpecifications(
            Long productId
    ) {

        getProduct(productId);

        return specificationRepository.findByProductId(productId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET SPECIFICATION BY ID
    @Transactional(readOnly = true)
    public ProductSpecificationResponse getSpecificationById(
            Long productId,
            Long specificationId
    ) {

        ProductSpecification specification =
                getSpecification(productId, specificationId);

        return mapToResponse(specification);
    }

    // UPDATE SPECIFICATION
    public ProductSpecificationResponse updateSpecification(
            Long productId,
            Long specificationId,
            ProductSpecificationRequest request
    ) {

        ProductSpecification specification =
                getSpecification(productId, specificationId);

        String specKey = normalizeKey(request.getSpecKey());

        String specValue = normalizeValue(request.getSpecValue());

        if (specificationRepository
                .existsByProductIdAndSpecKeyIgnoreCaseAndIdNot(
                        productId,
                        specKey,
                        specificationId
                )) {

            throw new IllegalArgumentException(
                    "Specification key already exists for this product"
            );
        }

        specification.setSpecKey(specKey);
        specification.setSpecValue(specValue);

        ProductSpecification updated =
                specificationRepository.save(specification);

        return mapToResponse(updated);
    }

    // DELETE SPECIFICATION
    public void deleteSpecification(
            Long productId,
            Long specificationId
    ) {

        ProductSpecification specification =
                getSpecification(productId, specificationId);

        specificationRepository.delete(specification);
    }

    // FIND PRODUCT
    private Product getProduct(Long productId) {

        return productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Product not found with ID: " + productId
                ));
    }

    // FIND SPECIFICATION
    private ProductSpecification getSpecification(
            Long productId,
            Long specificationId
    ) {

        return specificationRepository
                .findByIdAndProductId(specificationId, productId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Specification not found for this product"
                ));
    }

    // NORMALIZE KEY
    private String normalizeKey(String key) {

        return key.trim();
    }

    // NORMALIZE VALUE
    private String normalizeValue(String value) {

        return value.trim();
    }

    // ENTITY TO RESPONSE DTO
    private ProductSpecificationResponse mapToResponse(
            ProductSpecification specification
    ) {

        return new ProductSpecificationResponse(
                specification.getId(),
                specification.getProduct().getId(),
                specification.getSpecKey(),
                specification.getSpecValue()
        );
    }
}
