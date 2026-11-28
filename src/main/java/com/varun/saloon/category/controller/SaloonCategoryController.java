package com.varun.saloon.category.controller;

import com.varun.saloon.category.model.Category;
import com.varun.saloon.category.service.CategoryService;
import com.varun.saloon.saloon.dto.SaloonDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categories/saloon-owner")
@RequiredArgsConstructor
public class SaloonCategoryController {

    private final CategoryService categoryService;

    @PostMapping
    public ResponseEntity<Category> createCategory(
            @Valid @RequestBody Category category,
            Authentication authentication
    ) {
        SaloonDTO saloonDTO = new SaloonDTO();
        saloonDTO.setId(category.getSaloonId());

        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        Category savedCategory = categoryService.saveCategory(category, saloonDTO,
                Long.valueOf(authentication.getName()), admin);
        return ResponseEntity.ok(savedCategory);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCategory(
            @PathVariable Long id,
            Authentication authentication
    ) throws Exception {
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        categoryService.deleteCategoryById(id, Long.valueOf(authentication.getName()), admin);
        return ResponseEntity.ok("Category deleted successfully");
    }
}
