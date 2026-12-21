package org.example.backend.category.repo;

import org.example.backend.category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByStatusTrue();

    Optional<Category> findBySlug(String slug);

    boolean existsByCategoryNameIgnoreCase(String categoryName);

    boolean existsBySlug(String slug);

    boolean existsByCategoryNameIgnoreCaseAndIdNot(
            String categoryName,
            Long id
    );

    boolean existsBySlugAndIdNot(String slug, Long id);
}