package com.Varun.Controller;

import com.Varun.Model.Category;
import com.Varun.Service.categoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryContoller {

    private final categoryService categoryServie;

    @GetMapping("/saloon/{id}")
    public ResponseEntity<Set<Category>> getCategoriesBySaloon(
            @PathVariable Long id
    ) {
        Set<Category> categories = categoryServie.gellAllCategoriesBySaloonId(id);
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoriesById(
            @PathVariable Long id
    ) throws Exception {
        Category categories = categoryServie.getCategoryById(id);
        return ResponseEntity.ok(categories);
    }
}
