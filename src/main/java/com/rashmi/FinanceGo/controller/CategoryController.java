package com.rashmi.FinanceGo.controller;

import com.rashmi.FinanceGo.dto.CategoryRequest;
import com.rashmi.FinanceGo.dto.CategoryResponse;
import com.rashmi.FinanceGo.entity.Category;
import com.rashmi.FinanceGo.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CategoryRequest request,
                                                   Authentication authentication) {
        Category category = categoryService.create(authentication.getName(), request);
        CategoryResponse response = new CategoryResponse(category.getId(), category.getName(), category.getType());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> list(Authentication authentication) {
        List<CategoryResponse> result = new ArrayList<>();
        for (Category  category : categoryService.list(authentication.getName()))
        {
            result.add(new CategoryResponse(category.getId(), category.getName(), category.getType()));
        }
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        categoryService.delete(authentication.getName(),id);
        return ResponseEntity.noContent().build();
    }
    private CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getType());
    }
}
