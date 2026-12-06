package com.ecommerce.controller;

import com.ecommerce.dto.request.CategoryRequest;
import com.ecommerce.dto.response.CategoryResponse;
import com.ecommerce.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Slf4j
public class CategoryController {

    private final CategoryService categoryService;

    // Create a new category
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public CategoryResponse createCategory(
            @Valid @RequestBody CategoryRequest request) {
        log.info("Received request to create category");
        return categoryService.createCategory(request);
    }

    // Update an existing category
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{categoryId}")
    public CategoryResponse updateCategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody CategoryRequest request) {
        log.info("Received request to update category with ID: {}", categoryId);
        return categoryService.updateCategory(categoryId, request);
    }

    // Delete a category
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{categoryId}")
    public void deleteCategory(
            @PathVariable Long categoryId) {
        log.info("Received request to delete category with ID: {}", categoryId);
        categoryService.deleteCategory(categoryId);
    }

    // Get category by ID
    @GetMapping("/{categoryId}")
    public CategoryResponse getCategoryById(
            @PathVariable Long categoryId) {
        log.info("Received request to get category with ID: {}", categoryId);
        return categoryService.getCategoryById(categoryId);
    }

    // Get all categories
    @GetMapping
    public List<CategoryResponse> getAllCategories() {
        log.info("Received request to get all categories");
        return categoryService.getAllCategories();
    }
}
