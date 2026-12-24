
package org.example.backend.product.repo;

import org.example.backend.product.entity.ProductSpecification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductSpecificationRepository
        extends JpaRepository<ProductSpecification, Long> {

    // Get all specifications of a product
    List<ProductSpecification> findByProductId(Long productId);

    // Find a specification by ID and product ID
    Optional<ProductSpecification> findByIdAndProductId(
            Long id,
            Long productId
    );

    // Check duplicate specification key within a product
    boolean existsByProductIdAndSpecKeyIgnoreCase(
            Long productId,
            String specKey
    );

    // Check duplicate key excluding current specification
    boolean existsByProductIdAndSpecKeyIgnoreCaseAndIdNot(
            Long productId,
            String specKey,
            Long id
    );

    // Delete all specifications of a product
    void deleteByProductId(Long productId);
}
