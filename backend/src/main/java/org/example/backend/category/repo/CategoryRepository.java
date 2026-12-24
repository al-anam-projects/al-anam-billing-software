package org.example.backend.category.repo;

import org.example.backend.category.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    // Existing method
    List<Category> findByStatusTrue();

    // Paginated active categories
    Page<Category> findByStatusTrue(Pageable pageable);

    Optional<Category> findBySlug(String slug);

    boolean existsByCategoryNameIgnoreCase(String categoryName);

    boolean existsBySlug(String slug);

    boolean existsByCategoryNameIgnoreCaseAndIdNot(
            String categoryName,
            Long id
    );

    // Existing method
    List<Category> findByCategoryNameContainingIgnoreCase(String keyword);

    // Paginated category search
    Page<Category> findByCategoryNameContainingIgnoreCase(
            String keyword,
            Pageable pageable
    );

    boolean existsBySlugAndIdNot(String slug, Long id);
}