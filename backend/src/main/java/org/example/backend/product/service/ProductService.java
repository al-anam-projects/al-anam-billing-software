
        package org.example.backend.product.service;

import lombok.RequiredArgsConstructor;

import org.example.backend.config.CloudinaryService;

import org.example.backend.product.entity.Product;
import org.example.backend.product.entity.ProductSpecification;

import org.example.backend.product.repo.ProductRepository;

import org.example.backend.product.dto.ProductRequest;
import org.example.backend.product.dto.ProductResponse;
import org.example.backend.product.dto.ProductSpecificationRequest;
import org.example.backend.product.dto.ProductSpecificationResponse;

import org.example.backend.category.entity.Category;
import org.example.backend.category.repo.CategoryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final CloudinaryService cloudinaryService;

    private static final String MAIN_FOLDER =
            "alanam-vylux/product-images/main";

    private static final String SUB_FOLDER =
            "alanam-vylux/product-images/sub";


    // ==========================================
    // COMMON PAGINATION
    // ==========================================

    private Pageable createPageable(int page, int size) {

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);

        return PageRequest.of(
                safePage,
                safeSize,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
    }


    // ==========================================
    // STATUS FILTER
    // ALL = null
    // ACTIVE = true
    // DISABLED = false
    // ==========================================

    private Boolean getStatusFilter(String status) {

        if (status == null || status.isBlank()
                || status.equalsIgnoreCase("ALL")) {

            return null;
        }

        if (status.equalsIgnoreCase("ACTIVE")) {
            return true;
        }

        if (status.equalsIgnoreCase("DISABLED")) {
            return false;
        }

        throw new RuntimeException(
                "Invalid status. Use ALL, ACTIVE or DISABLED"
        );
    }


    // ==========================================
    // CREATE PRODUCT
    // ==========================================

    public ProductResponse createProduct(ProductRequest request) {

        if (productRepository.existsBySku(request.getSku().trim())) {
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

        validateSpecifications(request.getSpecifications());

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

        // Add specifications
        updateSpecifications(product, request.getSpecifications());

        // Upload images
        uploadMainImage(product, request.getMainImage());
        uploadSubImage1(product, request.getSubImage1());
        uploadSubImage2(product, request.getSubImage2());

        return mapToResponse(productRepository.save(product));
    }


    // ==========================================
    // ADMIN - GET ALL PRODUCTS
    // STATUS: ALL / ACTIVE / DISABLED
    // ==========================================

    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(
            int page,
            int size,
            String status
    ) {

        Pageable pageable = createPageable(page, size);

        System.out.println("TOTAL PRODUCTS: " +
                productRepository.count());

        Boolean statusFilter = getStatusFilter(status);

        if (statusFilter == null) {

            return productRepository.findAll(pageable)
                    .map(this::mapToResponse);
        }

        return productRepository.findByStatus(
                statusFilter,
                pageable
        ).map(this::mapToResponse);
    }


    // ==========================================
    // GET PRODUCT BY ID
    // ==========================================

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {

        return mapToResponse(getProduct(id));
    }


    // ==========================================
    // ADMIN - GET PRODUCTS BY CATEGORY
    // STATUS: ALL / ACTIVE / DISABLED
    // ==========================================

    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsByCategory(
            Long categoryId,
            int page,
            int size,
            String status
    ) {

        // Verify category exists, including inactive categories
        if (!categoryRepository.existsById(categoryId)) {
            throw new RuntimeException("Category not found");
        }

        Pageable pageable = createPageable(page, size);

        Boolean statusFilter = getStatusFilter(status);

        if (statusFilter == null) {

            return productRepository
                    .findByCategoryId(categoryId, pageable)
                    .map(this::mapToResponse);
        }

        return productRepository.findByCategoryIdAndStatus(
                categoryId,
                statusFilter,
                pageable
        ).map(this::mapToResponse);
    }


    // ==========================================
    // ADMIN - SEARCH PRODUCTS
    // STATUS: ALL / ACTIVE / DISABLED
    // ==========================================

    @Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(
            String keyword,
            int page,
            int size,
            String status
    ) {

        Pageable pageable = createPageable(page, size);

        Boolean statusFilter = getStatusFilter(status);

        if (keyword == null || keyword.isBlank()) {

            if (statusFilter == null) {

                return productRepository.findAll(pageable)
                        .map(this::mapToResponse);
            }

            return productRepository.findByStatus(
                    statusFilter,
                    pageable
            ).map(this::mapToResponse);
        }

        return productRepository.searchProducts(
                keyword.trim(),
                statusFilter,
                pageable
        ).map(this::mapToResponse);
    }


    // ==========================================
    // PUBLIC WEBSITE - GET ACTIVE PRODUCTS
    // ==========================================

    @Transactional(readOnly = true)
    public Page<ProductResponse> getPublicProducts(
            int page,
            int size
    ) {

        Pageable pageable = createPageable(page, size);

        return productRepository.findByStatusTrue(pageable)
                .map(this::mapToResponse);
    }


    // ==========================================
    // PUBLIC WEBSITE - GET ACTIVE PRODUCTS
    // BY CATEGORY
    // ==========================================

    @Transactional(readOnly = true)
    public Page<ProductResponse> getPublicProductsByCategory(
            Long categoryId,
            int page,
            int size
    ) {

        getActiveCategory(categoryId);

        Pageable pageable = createPageable(page, size);

        return productRepository
                .findByCategoryIdAndStatusTrue(categoryId, pageable)
                .map(this::mapToResponse);
    }


    // ==========================================
    // PUBLIC WEBSITE - SEARCH ACTIVE PRODUCTS
    // ==========================================

    @Transactional(readOnly = true)
    public Page<ProductResponse> searchPublicProducts(
            String keyword,
            int page,
            int size
    ) {

        Pageable pageable = createPageable(page, size);

        if (keyword == null || keyword.isBlank()) {

            return productRepository.findByStatusTrue(pageable)
                    .map(this::mapToResponse);
        }

        return productRepository.searchActiveProducts(
                keyword.trim(),
                pageable
        ).map(this::mapToResponse);
    }


    // ==========================================
    // UPDATE PRODUCT
    // ==========================================

    public ProductResponse updateProduct(Long id, ProductRequest request) {

        Product product = getProduct(id);

        if (productRepository.existsBySkuAndIdNot(
                request.getSku().trim(), id)) {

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

        validateSpecifications(request.getSpecifications());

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

        // Replace specifications
        updateSpecifications(product, request.getSpecifications());

        // Replace images if new images are provided
        replaceMainImage(product, request.getMainImage());
        replaceSubImage1(product, request.getSubImage1());
        replaceSubImage2(product, request.getSubImage2());

        return mapToResponse(productRepository.save(product));
    }


    // ==========================================
    // VALIDATE SPECIFICATIONS
    // ==========================================

    private void validateSpecifications(
            List<ProductSpecificationRequest> specifications
    ) {

        if (specifications == null || specifications.isEmpty()) {
            return;
        }

        Set<String> keys = new HashSet<>();

        for (ProductSpecificationRequest specification : specifications) {

            if (specification == null) {
                throw new RuntimeException(
                        "Specification cannot be null"
                );
            }

            String key = specification.getSpecKey();
            String value = specification.getSpecValue();

            if (key == null || key.isBlank()) {
                throw new RuntimeException(
                        "Specification key is required"
                );
            }

            if (value == null || value.isBlank()) {
                throw new RuntimeException(
                        "Specification value is required"
                );
            }

            String normalizedKey = key.trim().toLowerCase(Locale.ROOT);

            if (!keys.add(normalizedKey)) {
                throw new RuntimeException(
                        "Duplicate specification key: " + key
                );
            }
        }
    }


    // ==========================================
    // ADD / REPLACE PRODUCT SPECIFICATIONS
    // ==========================================

    private void updateSpecifications(
            Product product,
            List<ProductSpecificationRequest> specifications
    ) {

        if (product.getSpecifications() == null) {
            product.setSpecifications(new ArrayList<>());
        }

        product.getSpecifications().clear();

        if (specifications == null || specifications.isEmpty()) {
            return;
        }

        for (ProductSpecificationRequest request : specifications) {

            ProductSpecification specification =
                    new ProductSpecification();

            specification.setProduct(product);
            specification.setSpecKey(request.getSpecKey().trim());
            specification.setSpecValue(request.getSpecValue().trim());

            product.getSpecifications().add(specification);
        }
    }


    // ==========================================
    // DELETE INDIVIDUAL PRODUCT IMAGE
    // imageType: main, sub1, sub2
    // ==========================================

    public ProductResponse deleteProductImage(Long id, String imageType) {

        Product product = getProduct(id);

        switch (imageType.toLowerCase(Locale.ROOT)) {

            case "main" -> {

                String oldPublicId = product.getMainImagePublicId();

                product.setMainImageUrl(null);
                product.setMainImagePublicId(null);

                saveAndDeleteOldImage(product, oldPublicId);
            }

            case "sub1" -> {

                String oldPublicId = product.getSubImage1PublicId();

                product.setSubImage1Url(null);
                product.setSubImage1PublicId(null);

                saveAndDeleteOldImage(product, oldPublicId);
            }

            case "sub2" -> {

                String oldPublicId = product.getSubImage2PublicId();

                product.setSubImage2Url(null);
                product.setSubImage2PublicId(null);

                saveAndDeleteOldImage(product, oldPublicId);
            }

            default -> throw new RuntimeException(
                    "Invalid image type. Use main, sub1 or sub2"
            );
        }

        return mapToResponse(product);
    }


    // ==========================================
    // TOGGLE PRODUCT STATUS
    // ==========================================

    public ProductResponse toggleProductStatus(Long id) {

        Product product = getProduct(id);

        product.setStatus(!Boolean.TRUE.equals(product.getStatus()));

        return mapToResponse(productRepository.save(product));
    }


    // ==========================================
    // UPLOAD MAIN IMAGE
    // ==========================================

    private void uploadMainImage(Product product, MultipartFile file) {

        if (file == null || file.isEmpty()) {
            return;
        }

        Map<String, Object> result =
                cloudinaryService.uploadImage(file, MAIN_FOLDER);

        product.setMainImageUrl((String) result.get("url"));
        product.setMainImagePublicId((String) result.get("publicId"));
    }


    // ==========================================
    // UPLOAD SUB IMAGE 1
    // ==========================================

    private void uploadSubImage1(Product product, MultipartFile file) {

        if (file == null || file.isEmpty()) {
            return;
        }

        Map<String, Object> result =
                cloudinaryService.uploadImage(file, SUB_FOLDER);

        product.setSubImage1Url((String) result.get("url"));
        product.setSubImage1PublicId((String) result.get("publicId"));
    }


    // ==========================================
    // UPLOAD SUB IMAGE 2
    // ==========================================

    private void uploadSubImage2(Product product, MultipartFile file) {

        if (file == null || file.isEmpty()) {
            return;
        }

        Map<String, Object> result =
                cloudinaryService.uploadImage(file, SUB_FOLDER);

        product.setSubImage2Url((String) result.get("url"));
        product.setSubImage2PublicId((String) result.get("publicId"));
    }


    // ==========================================
    // REPLACE MAIN IMAGE
    // ==========================================

    private void replaceMainImage(Product product, MultipartFile file) {

        if (file == null || file.isEmpty()) {
            return;
        }

        String oldPublicId = product.getMainImagePublicId();

        uploadMainImage(product, file);

        scheduleImageDeletion(oldPublicId);
    }


    // ==========================================
    // REPLACE SUB IMAGE 1
    // ==========================================

    private void replaceSubImage1(Product product, MultipartFile file) {

        if (file == null || file.isEmpty()) {
            return;
        }

        String oldPublicId = product.getSubImage1PublicId();

        uploadSubImage1(product, file);

        scheduleImageDeletion(oldPublicId);
    }


    // ==========================================
    // REPLACE SUB IMAGE 2
    // ==========================================

    private void replaceSubImage2(Product product, MultipartFile file) {

        if (file == null || file.isEmpty()) {
            return;
        }

        String oldPublicId = product.getSubImage2PublicId();

        uploadSubImage2(product, file);

        scheduleImageDeletion(oldPublicId);
    }


    // ==========================================
    // SAVE PRODUCT AND DELETE OLD IMAGE
    // AFTER DATABASE COMMIT
    // ==========================================

    private void saveAndDeleteOldImage(
            Product product,
            String oldPublicId
    ) {

        productRepository.saveAndFlush(product);

        scheduleImageDeletion(oldPublicId);
    }


    // ==========================================
    // DELETE OLD CLOUDINARY IMAGE AFTER COMMIT
    // ==========================================

    private void scheduleImageDeletion(String publicId) {

        if (publicId == null || publicId.isBlank()) {
            return;
        }

        if (TransactionSynchronizationManager.isSynchronizationActive()) {

            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {

                        @Override
                        public void afterCommit() {
                            cloudinaryService.deleteImage(publicId);
                        }
                    }
            );

        } else {

            cloudinaryService.deleteImage(publicId);
        }
    }


    // ==========================================
    // GET PRODUCT ENTITY
    // ==========================================

    private Product getProduct(Long id) {

        return productRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Product not found with ID: " + id
                        )
                );
    }


    // ==========================================
    // GET ACTIVE CATEGORY
    // ==========================================

    private Category getActiveCategory(Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new RuntimeException("Category not found")
                );

        if (!Boolean.TRUE.equals(category.getStatus())) {
            throw new RuntimeException(
                    "Cannot assign inactive category"
            );
        }

        return category;
    }


    // ==========================================
    // PRICE VALIDATION
    // ==========================================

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


    // ==========================================
    // GENERATE SLUG
    // ==========================================

    private String generateSlug(String value) {

        return value.toLowerCase(Locale.ROOT)
                .trim()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
    }


    // ==========================================
    // MAP ENTITY TO RESPONSE DTO
    // ==========================================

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
                    .divide(
                            product.getMrp(),
                            2,
                            RoundingMode.HALF_UP
                    );
        }

        // Map specifications
        List<ProductSpecificationResponse> specificationResponses =
                new ArrayList<>();

        if (product.getSpecifications() != null) {

            specificationResponses = product.getSpecifications()
                    .stream()
                    .map(specification ->
                            new ProductSpecificationResponse(
                                    specification.getId(),
                                    product.getId(),
                                    specification.getSpecKey(),
                                    specification.getSpecValue()
                            )
                    )
                    .toList();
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

                // MAIN IMAGE
                product.getMainImageUrl(),
                product.getMainImagePublicId(),

                // SUB IMAGE 1
                product.getSubImage1Url(),
                product.getSubImage1PublicId(),

                // SUB IMAGE 2
                product.getSubImage2Url(),
                product.getSubImage2PublicId(),

                product.getStatus(),
                product.getCreatedAt(),
                product.getUpdatedAt(),

                // SPECIFICATIONS
                specificationResponses
        );
    }
}
