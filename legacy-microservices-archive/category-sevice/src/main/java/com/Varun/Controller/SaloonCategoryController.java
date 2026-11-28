package com.Varun.Controller;

import com.Varun.DTO.SaloonDTO;
import com.Varun.Model.Category;
import com.Varun.Service.categoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/categories/saloon-owner")
public class SaloonCategoryController {

    private final categoryService categoryServie;


    @PostMapping()
    public ResponseEntity<Category> createCatogory(
            @Valid @RequestBody Category category,
            Authentication authentication
    ) {
        SaloonDTO saloonDTO = new SaloonDTO();
        saloonDTO.setId(category.getSaloonId());

        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        Category savecategories = categoryServie.saveCategory(category, saloonDTO,
                Long.valueOf(authentication.getName()), admin);
        return ResponseEntity.ok(savecategories);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCateory(
            @PathVariable Long id,
            Authentication authentication
    ) throws Exception {
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        categoryServie.deleteCategoryById(id, Long.valueOf(authentication.getName()), admin);
        return ResponseEntity.ok("Category deleted successfully");
    }
}
