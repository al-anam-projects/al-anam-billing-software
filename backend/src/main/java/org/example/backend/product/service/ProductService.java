
package org.example.backend.product.service;

import lombok.RequiredArgsConstructor;

import org.example.backend.product.entity.Product;
import org.example.backend.product.repo.ProductRepository;
import org.example.backend.product.dto.ProductRequest;
import org.example.backend.product.dto.ProductResponse;

import org.example.backend.category.entity.Category;
import org.example.backend.category.repo.CategoryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    // CREATE PRODUCT
    public ProductResponse createProduct(ProductRequest request) {

        if (productRepository.existsBySku(request.getSku())) {
            throw new RuntimeException("SKU already exists");
        }

        Category category = getActiveCategory(request.getCategoryId());

        validatePrices(request);

        String slug = generateSlug(
                request.getProductName() + "-" + request.getVariantName()
        );

        if (productRepository.existsBySlug(slug)) {
            throw new RuntimeException("Product slug already exists");
        }

        Product product = new Product();

        product.setProductName(request.getProductName().trim());
        product.setVariantName(request.getVariantName().trim());
        product.setSku(request.getSku().trim());
        product.setSlug(slug);
        product.setBrand(
                request.getBrand() == null || request.getBrand().isBlank()
                        ? "Vylux"
                        : request.getBrand().trim()
        );
        product.setModelNumber(request.getModelNumber());
        product.setCategory(category);

        product.setPurchasePrice(request.getPurchasePrice());
        product.setWholesalePrice(request.getWholesalePrice());
        product.setRetailPrice(request.getRetailPrice());
        product.setMrp(request.getMrp());

        product.setStatus(true);

        return mapToResponse(productRepository.save(product));
    }

    // GET ALL ACTIVE PRODUCTS
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {

        return productRepository.findByStatusTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET PRODUCT BY ID
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {

        Product product = getProduct(id);

        return mapToResponse(product);
    }

    // GET PRODUCTS BY CATEGORY
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByCategory(Long categoryId) {

        return productRepository.findByCategoryIdAndStatusTrue(categoryId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // SEARCH PRODUCTS
    @Transactional(readOnly = true)
    public List<ProductResponse> searchProducts(String keyword) {

        String search = keyword.trim();

        return productRepository
                .findByProductNameContainingIgnoreCaseAndStatusTrue(search)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // UPDATE PRODUCT
    public ProductResponse updateProduct(Long id, ProductRequest request) {

        Product product = getProduct(id);

        if (productRepository.existsBySkuAndIdNot(request.getSku(), id)) {
            throw new RuntimeException("SKU already exists");
        }

        Category category = getActiveCategory(request.getCategoryId());

        validatePrices(request);

        String slug = generateSlug(
                request.getProductName() + "-" + request.getVariantName()
        );

        if (productRepository.existsBySlugAndIdNot(slug, id)) {
            throw new RuntimeException("Product slug already exists");
        }

        product.setProductName(request.getProductName().trim());
        product.setVariantName(request.getVariantName().trim());
        product.setSku(request.getSku().trim());
        product.setSlug(slug);
        product.setBrand(
                request.getBrand() == null || request.getBrand().isBlank()
                        ? "Vylux"
                        : request.getBrand().trim()
        );
        product.setModelNumber(request.getModelNumber());
        product.setCategory(category);

        product.setPurchasePrice(request.getPurchasePrice());
        product.setWholesalePrice(request.getWholesalePrice());
        product.setRetailPrice(request.getRetailPrice());
        product.setMrp(request.getMrp());

        return mapToResponse(productRepository.save(product));
    }

    // TOGGLE PRODUCT STATUS
    public ProductResponse toggleProductStatus(Long id) {

        Product product = getProduct(id);

        product.setStatus(!product.getStatus());

        return mapToResponse(productRepository.save(product));
    }

    // GET PRODUCT ENTITY
    private Product getProduct(Long id) {

        return productRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found with ID: " + id)
                );
    }

    // GET ACTIVE CATEGORY
    private Category getActiveCategory(Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new RuntimeException("Category not found")
                );

        if (!Boolean.TRUE.equals(category.getStatus())) {
            throw new RuntimeException("Cannot assign inactive category");
        }

        return category;
    }

    // PRICE VALIDATION
    private void validatePrices(ProductRequest request) {

        BigDecimal purchase = request.getPurchasePrice();
        BigDecimal wholesale = request.getWholesalePrice();
        BigDecimal retail = request.getRetailPrice();
        BigDecimal mrp = request.getMrp();

        if (wholesale.compareTo(purchase) < 0) {
            throw new RuntimeException(
                    "Wholesale price cannot be less than purchase price"
            );
        }

        if (retail.compareTo(wholesale) < 0) {
            throw new RuntimeException(
                    "Retail price cannot be less than wholesale price"
            );
        }

        if (mrp.compareTo(retail) < 0) {
            throw new RuntimeException(
                    "MRP cannot be less than retail price"
            );
        }
    }

    // GENERATE SLUG
    private String generateSlug(String value) {

        return value.toLowerCase(Locale.ROOT)
                .trim()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
    }

    // MAP ENTITY TO RESPONSE DTO
    private ProductResponse mapToResponse(Product product) {

        BigDecimal discountAmount =
                product.getMrp().subtract(product.getRetailPrice());

        if (discountAmount.compareTo(BigDecimal.ZERO) < 0) {
            discountAmount = BigDecimal.ZERO;
        }

        BigDecimal discountPercentage = BigDecimal.ZERO;

        if (product.getMrp().compareTo(BigDecimal.ZERO) > 0) {

            discountPercentage = discountAmount
                    .multiply(BigDecimal.valueOf(100))
                    .divide(product.getMrp(), 2, RoundingMode.HALF_UP);
        }

        return new ProductResponse(
                product.getId(),
                product.getProductName(),
                product.getVariantName(),
                product.getSku(),
                product.getSlug(),
                product.getBrand(),
                product.getModelNumber(),
                product.getCategory().getId(),
                product.getCategory().getCategoryName(),
                product.getPurchasePrice(),
                product.getWholesalePrice(),
                product.getRetailPrice(),
                product.getMrp(),
                discountAmount,
                discountPercentage,
                product.getStatus(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
