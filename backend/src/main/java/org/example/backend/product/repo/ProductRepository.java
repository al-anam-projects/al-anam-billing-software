
package org.example.backend.product.repo;

import org.example.backend.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Get all active products
    List<Product> findByStatusTrue();

    // Get active products by category
    List<Product> findByCategoryIdAndStatusTrue(Long categoryId);

    // Find product by SKU
    Optional<Product> findBySku(String sku);

    // Find product by slug
    Optional<Product> findBySlug(String slug);

    // Check duplicate SKU
    boolean existsBySku(String sku);

    // Check duplicate slug
    boolean existsBySlug(String slug);

    // Check duplicate SKU excluding current product
    boolean existsBySkuAndIdNot(String sku, Long id);

    // Check duplicate slug excluding current product
    boolean existsBySlugAndIdNot(String slug, Long id);

    // Search products by name
    List<Product> findByProductNameContainingIgnoreCaseAndStatusTrue(String productName);

    // Search products by SKU
    List<Product> findBySkuContainingIgnoreCaseAndStatusTrue(String sku);

    // Search products by brand
    List<Product> findByBrandContainingIgnoreCaseAndStatusTrue(String brand);
}
