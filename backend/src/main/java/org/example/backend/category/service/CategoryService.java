package org.example.backend.category.service;

import lombok.RequiredArgsConstructor;

import org.example.backend.category.dto.CategoryRequest;
import org.example.backend.category.dto.CategoryResponse;

import org.example.backend.category.entity.Category;

import org.example.backend.category.repo.CategoryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    // CREATE CATEGORY
    public CategoryResponse createCategory(CategoryRequest request) {

        String categoryName = request.getCategoryName().trim();

        if (categoryRepository.existsByCategoryNameIgnoreCase(categoryName)) {
            throw new RuntimeException("Category name already exists");
        }

        String slug = generateSlug(categoryName);

        if (categoryRepository.existsBySlug(slug)) {
            throw new RuntimeException("Category slug already exists");
        }

        Category category = new Category();

        category.setCategoryName(categoryName);
        category.setSlug(slug);
        category.setDescription(request.getDescription());
        category.setStatus(true);

        Category savedCategory = categoryRepository.save(category);

        return mapToResponse(savedCategory);
    }

    // GET ALL ACTIVE CATEGORIES
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {

        return categoryRepository.findByStatusTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET CATEGORY BY ID
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {

        Category category = getCategory(id);

        return mapToResponse(category);
    }

    // UPDATE CATEGORY
    public CategoryResponse updateCategory(
            Long id,
            CategoryRequest request) {

        Category category = getCategory(id);

        String categoryName = request.getCategoryName().trim();

        if (categoryRepository
                .existsByCategoryNameIgnoreCaseAndIdNot(categoryName, id)) {

            throw new RuntimeException("Category name already exists");
        }

        String slug = generateSlug(categoryName);

        if (categoryRepository.existsBySlugAndIdNot(slug, id)) {
            throw new RuntimeException("Category slug already exists");
        }

        category.setCategoryName(categoryName);
        category.setSlug(slug);
        category.setDescription(request.getDescription());

        Category updatedCategory = categoryRepository.save(category);

        return mapToResponse(updatedCategory);
    }

    // TOGGLE CATEGORY STATUS
    public CategoryResponse toggleCategoryStatus(Long id) {

        Category category = getCategory(id);

        category.setStatus(!category.getStatus());

        Category updatedCategory = categoryRepository.save(category);

        return mapToResponse(updatedCategory);
    }

    // SEARCH CATEGORY
    @Transactional(readOnly = true)
    public List<CategoryResponse> searchCategories(String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            throw new RuntimeException("Search keyword is required");
        }

        String searchKeyword = keyword.trim();

        return categoryRepository
                .findAll()
                .stream()
                .filter(category ->
                        category.getCategoryName()
                                .toLowerCase(Locale.ROOT)
                                .contains(searchKeyword.toLowerCase(Locale.ROOT))
                )
                .map(this::mapToResponse)
                .toList();
    }

    // GENERATE SLUG
    private String generateSlug(String categoryName) {

        return categoryName
                .toLowerCase(Locale.ROOT)
                .trim()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }

    // GET CATEGORY
    private Category getCategory(Long id) {

        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Category not found"));
    }

    // MAP ENTITY TO RESPONSE
    private CategoryResponse mapToResponse(Category category) {

        CategoryResponse response = new CategoryResponse();

        response.setId(category.getId());
        response.setCategoryName(category.getCategoryName());
        response.setSlug(category.getSlug());
        response.setDescription(category.getDescription());
        response.setStatus(category.getStatus());
        response.setCreatedAt(category.getCreatedAt());
        response.setUpdatedAt(category.getUpdatedAt());

        return response;
    }
}