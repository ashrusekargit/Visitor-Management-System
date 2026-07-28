package com.vms.controller;

import com.vms.dto.ApiResponse;
import com.vms.dto.VisitorCategoryDto;
import com.vms.service.VisitorCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Tag(name = "Visitor Category Management", description = "CRUD operations for visitor categories (Interview, Vendor, VIP, Guest, etc.)")
public class VisitorCategoryController {

    private final VisitorCategoryService visitorCategoryService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    @Operation(summary = "Create visitor category")
    public ResponseEntity<ApiResponse<VisitorCategoryDto>> createCategory(@Valid @RequestBody VisitorCategoryDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Category created", visitorCategoryService.createCategory(dto)));
    }

    @GetMapping
    @Operation(summary = "Get all visitor categories")
    public ResponseEntity<ApiResponse<List<VisitorCategoryDto>>> getAllCategories() {
        return ResponseEntity.ok(ApiResponse.success(visitorCategoryService.getAllCategories()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID")
    public ResponseEntity<ApiResponse<VisitorCategoryDto>> getCategoryById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(visitorCategoryService.getCategoryById(id)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    @Operation(summary = "Update visitor category")
    public ResponseEntity<ApiResponse<VisitorCategoryDto>> updateCategory(@PathVariable String id, @Valid @RequestBody VisitorCategoryDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Category updated", visitorCategoryService.updateCategory(id, dto)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Delete visitor category")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable String id) {
        visitorCategoryService.deleteCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Category deleted", null));
    }
}
