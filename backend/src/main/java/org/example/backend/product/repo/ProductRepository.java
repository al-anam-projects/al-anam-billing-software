
        package org.example.backend.product.repo;

import org.example.backend.product.entity.Product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // ==========================================
    // ADMIN - PRODUCT MANAGEMENT
    // ==========================================

    // GET ALL PRODUCTS (ACTIVE + DISABLED)
    Page<Product> findAll(Pageable pageable);

    // GET PRODUCTS BY STATUS
    // true = Active
    // false = Disabled
    Page<Product> findByStatus(Boolean status, Pageable pageable);

    // GET PRODUCTS BY CATEGORY
    Page<Product> findByCategoryId(
            Long categoryId,
            Pageable pageable
    );

    // GET PRODUCTS BY CATEGORY AND STATUS
    Page<Product> findByCategoryIdAndStatus(
            Long categoryId,
            Boolean status,
            Pageable pageable
    );


    // ==========================================
    // PUBLIC WEBSITE - ACTIVE PRODUCTS ONLY
    // ==========================================

    // GET ALL ACTIVE PRODUCTS
    Page<Product> findByStatusTrue(Pageable pageable);

    // GET ACTIVE PRODUCTS BY CATEGORY
    Page<Product> findByCategoryIdAndStatusTrue(
            Long categoryId,
            Pageable pageable
    );


    // ==========================================
    // PRODUCT LOOKUP
    // ==========================================

    // FIND PRODUCT BY SKU
    Optional<Product> findBySku(String sku);

    // FIND PRODUCT BY SLUG
    Optional<Product> findBySlug(String slug);


    // ==========================================
    // DUPLICATE VALIDATION
    // ==========================================

    // CHECK DUPLICATE SKU
    boolean existsBySku(String sku);

    // CHECK DUPLICATE SLUG
    boolean existsBySlug(String slug);

    // CHECK DUPLICATE SKU EXCLUDING CURRENT PRODUCT
    boolean existsBySkuAndIdNot(
            String sku,
            Long id
    );

    // CHECK DUPLICATE SLUG EXCLUDING CURRENT PRODUCT
    boolean existsBySlugAndIdNot(
            String slug,
            Long id
    );


    // ==========================================
    // PUBLIC WEBSITE - ACTIVE PRODUCT SEARCH
    // ==========================================

    // SEARCH ACTIVE PRODUCTS BY NAME
    Page<Product> findByProductNameContainingIgnoreCaseAndStatusTrue(
            String productName,
            Pageable pageable
    );

    // SEARCH ACTIVE PRODUCTS BY SKU
    Page<Product> findBySkuContainingIgnoreCaseAndStatusTrue(
            String sku,
            Pageable pageable
    );

    // SEARCH ACTIVE PRODUCTS BY BRAND
    Page<Product> findByBrandContainingIgnoreCaseAndStatusTrue(
            String brand,
            Pageable pageable
    );

    // SEARCH ACTIVE PRODUCTS BY NAME, SKU OR BRAND
    @Query("""
            SELECT p FROM Product p
            WHERE p.status = true
            AND (
                LOWER(p.productName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(p.brand) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            """)
    Page<Product> searchActiveProducts(
            @Param("keyword") String keyword,
            Pageable pageable
    );


    // ==========================================
    // ADMIN - SEARCH WITH STATUS FILTER
    // ==========================================

    // status = null  -> All products
    // status = true  -> Active products
    // status = false -> Disabled products
    @Query("""
            SELECT p FROM Product p
            WHERE (
                :status IS NULL OR p.status = :status
            )
            AND (
                LOWER(p.productName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(p.brand) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            """)
    Page<Product> searchProducts(
            @Param("keyword") String keyword,
            @Param("status") Boolean status,
            Pageable pageable
    );


    // ADMIN - SEARCH BY CATEGORY WITH STATUS FILTER
    @Query("""
            SELECT p FROM Product p
            WHERE p.category.id = :categoryId
            AND (
                :status IS NULL OR p.status = :status
            )
            AND (
                LOWER(p.productName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(p.brand) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            """)
    Page<Product> searchProductsByCategory(
            @Param("categoryId") Long categoryId,
            @Param("keyword") String keyword,
            @Param("status") Boolean status,
            Pageable pageable
    );

}
