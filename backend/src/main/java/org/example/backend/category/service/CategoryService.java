
package org.example.backend.category.service;

import lombok.RequiredArgsConstructor;

import org.example.backend.category.dto.CategoryRequest;
import org.example.backend.category.dto.CategoryResponse;
import org.example.backend.category.entity.Category;
import org.example.backend.category.repo.CategoryRepository;
import org.example.backend.config.CloudinaryService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CloudinaryService cloudinaryService;

    // GET ALL ACTIVE CATEGORIES
    @Transactional(readOnly = true)
    public Page<CategoryResponse> getAllCategories(Pageable pageable) {

        return categoryRepository
                .findByStatusTrue(pageable)
                .map(this::mapToResponse);
    }

    // GET ALL CATEGORIES FOR ADMIN
    @Transactional(readOnly = true)
    public Page<CategoryResponse> getAllCategoriesForAdmin(
            Pageable pageable) {

        return categoryRepository
                .findAll(pageable)
                .map(this::mapToResponse);
    }

    // GET CATEGORY BY ID
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Category not found"));

        return mapToResponse(category);
    }

    // SEARCH CATEGORIES
    @Transactional(readOnly = true)
    public Page<CategoryResponse> searchCategories(
            String keyword,
            Pageable pageable) {

        if (keyword == null || keyword.trim().isEmpty()) {
            throw new RuntimeException("Search keyword is required");
        }

        return categoryRepository
                .findByCategoryNameContainingIgnoreCase(
                        keyword.trim(),
                        pageable
                )
                .map(this::mapToResponse);
    }

    // CREATE CATEGORY
    @Transactional
    public CategoryResponse createCategory(
            CategoryRequest request,
            MultipartFile image) {

        String categoryName = request.getCategoryName().trim();

        // Check duplicate category name
        if (categoryRepository.existsByCategoryNameIgnoreCase(categoryName)) {
            throw new RuntimeException("Category name already exists");
        }

        Category category = new Category();

        category.setCategoryName(categoryName);
        category.setDescription(normalizeDescription(request.getDescription()));
        category.setSlug(generateUniqueSlug(categoryName, null));
        category.setStatus(true);

        // Upload optional image
        if (image != null && !image.isEmpty()) {

            Map<String, Object> uploadResult =
                    cloudinaryService.uploadImage(image, "categories");

            category.setImageUrl((String) uploadResult.get("url"));
            category.setImagePublicId((String) uploadResult.get("publicId"));
        }

        Category savedCategory = categoryRepository.save(category);

        return mapToResponse(savedCategory);
    }

    // UPDATE CATEGORY
    @Transactional
    public CategoryResponse updateCategory(
            Long id,
            CategoryRequest request,
            MultipartFile image) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Category not found"));

        String categoryName = request.getCategoryName().trim();

        // Check duplicate name excluding current category
        if (categoryRepository
                .existsByCategoryNameIgnoreCaseAndIdNot(categoryName, id)) {

            throw new RuntimeException("Category name already exists");
        }

        // Update slug only when category name changes
        if (!category.getCategoryName().equalsIgnoreCase(categoryName)) {
            category.setSlug(generateUniqueSlug(categoryName, id));
        }

        category.setCategoryName(categoryName);
        category.setDescription(normalizeDescription(request.getDescription()));

        // Keep existing image unless a new image is uploaded
        if (image != null && !image.isEmpty()) {

            String oldPublicId = category.getImagePublicId();

            Map<String, Object> uploadResult =
                    cloudinaryService.uploadImage(image, "categories");

            category.setImageUrl((String) uploadResult.get("url"));
            category.setImagePublicId((String) uploadResult.get("publicId"));

            Category savedCategory = categoryRepository.save(category);

            // Delete old image after the new image has been saved
            if (oldPublicId != null && !oldPublicId.isBlank()) {
                cloudinaryService.deleteImage(oldPublicId);
            }

            return mapToResponse(savedCategory);
        }

        Category savedCategory = categoryRepository.save(category);

        return mapToResponse(savedCategory);
    }

    // TOGGLE CATEGORY STATUS
    @Transactional
    public CategoryResponse toggleCategoryStatus(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Category not found"));

        category.setStatus(!category.getStatus());

        return mapToResponse(categoryRepository.save(category));
    }

    // DELETE CATEGORY IMAGE
    @Transactional
    public CategoryResponse deleteCategoryImage(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Category not found"));

        if (category.getImagePublicId() != null
                && !category.getImagePublicId().isBlank()) {

            cloudinaryService.deleteImage(category.getImagePublicId());
        }

        category.setImageUrl(null);
        category.setImagePublicId(null);

        return mapToResponse(categoryRepository.save(category));
    }

    // GENERATE UNIQUE SLUG
    private String generateUniqueSlug(String categoryName, Long currentId) {

        String baseSlug = categoryName
                .toLowerCase()
                .trim()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");

        if (baseSlug.isBlank()) {
            baseSlug = "category";
        }

        String slug = baseSlug;
        int counter = 1;

        while (currentId == null
                ? categoryRepository.existsBySlug(slug)
                : categoryRepository.existsBySlugAndIdNot(slug, currentId)) {

            slug = baseSlug + "-" + counter;
            counter++;
        }

        return slug;
    }

    // NORMALIZE DESCRIPTION
    private String normalizeDescription(String description) {

        if (description == null || description.trim().isEmpty()) {
            return null;
        }

        return description.trim();
    }

    // MAP ENTITY TO RESPONSE
    private CategoryResponse mapToResponse(Category category) {

        return new CategoryResponse(
                category.getId(),
                category.getCategoryName(),
                category.getSlug(),
                category.getDescription(),
                category.getImageUrl(),
                category.getImagePublicId(),
                category.getStatus(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }
}
