
package org.example.backend.category.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.example.backend.category.dto.CategoryRequest;
import org.example.backend.category.dto.CategoryResponse;
import org.example.backend.category.service.CategoryService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/alanam-billing/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    // CREATE CATEGORY
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CategoryResponse> createCategory(
            @Valid @RequestPart("category") CategoryRequest request,
            @RequestPart(value = "image", required = false)
            MultipartFile image) {

        return ResponseEntity.ok(
                categoryService.createCategory(request, image)
        );
    }

    // GET ALL CATEGORIES FOR ADMIN - PAGINATION
    @GetMapping("/all")
    public ResponseEntity<Page<CategoryResponse>>
    getAllCategoriesForAdmin(
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable) {

        return ResponseEntity.ok(
                categoryService.getAllCategoriesForAdmin(pageable)
        );
    }

    // GET ALL ACTIVE CATEGORIES - PAGINATION
    @GetMapping
    public ResponseEntity<Page<CategoryResponse>> getAllCategories(
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable) {

        return ResponseEntity.ok(
                categoryService.getAllCategories(pageable)
        );
    }

    // GET CATEGORY BY ID
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getCategoryById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                categoryService.getCategoryById(id)
        );
    }

    // SEARCH CATEGORIES - PAGINATION
    @GetMapping("/search")
    public ResponseEntity<Page<CategoryResponse>> searchCategories(
            @RequestParam String keyword,
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable) {

        return ResponseEntity.ok(
                categoryService.searchCategories(keyword, pageable)
        );
    }

    // UPDATE CATEGORY
    @PutMapping(
            value = "/{id}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long id,
            @Valid @RequestPart("category") CategoryRequest request,
            @RequestPart(value = "image", required = false)
            MultipartFile image) {

        return ResponseEntity.ok(
                categoryService.updateCategory(id, request, image)
        );
    }

    // TOGGLE CATEGORY STATUS
    @PatchMapping("/{id}/toggle-status")
    public ResponseEntity<CategoryResponse> toggleCategoryStatus(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                categoryService.toggleCategoryStatus(id)
        );
    }

    // DELETE CATEGORY IMAGE
    @DeleteMapping("/{id}/image")
    public ResponseEntity<CategoryResponse> deleteCategoryImage(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                categoryService.deleteCategoryImage(id)
        );
    }
}
