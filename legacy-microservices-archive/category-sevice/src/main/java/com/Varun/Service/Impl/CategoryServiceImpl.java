package com.Varun.Service.Impl;

import com.Varun.DTO.SaloonDTO;
import com.Varun.Model.Category;
import com.Varun.Repository.CategoryRepository;
import com.Varun.Service.categoryService;
import com.varun.Model.Saloon;
import com.varun.Service.SaloonService;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
public class CategoryServiceImpl implements categoryService {

    private final CategoryRepository categoryRepository;
    private final SaloonService saloonService;

    public CategoryServiceImpl(CategoryRepository categoryRepository, SaloonService saloonService) {
        this.categoryRepository = categoryRepository;
        this.saloonService = saloonService;
    }

    @Override
    public Category saveCategory(Category category, SaloonDTO saloonDTO, Long currentUserId, boolean admin) {
        Saloon saloon = getSaloon(saloonDTO.getId());
        ensureOwner(saloon, currentUserId, admin);
        Category newcategory = new Category();
        newcategory.setName(category.getName());
        newcategory.setSaloonId(saloon.getId());
        newcategory.setImage(category.getImage());
        return categoryRepository.save(newcategory);
    }

    @Override
    public Set<Category> gellAllCategoriesBySaloonId(Long Id) {
        return categoryRepository.findBySaloonId(Id);
    }

    @Override
    public Category getCategoryById(Long Id) throws Exception {
        Category category = categoryRepository.findById(Id).orElse(null);
        if (category == null) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND,
                    "Category not found: " + Id);
        }
        return category;
    }

    @Override
    public void deleteCategoryById(Long Id, Long currentUserId, boolean admin) throws Exception {
        Category category = getCategoryById(Id);
        ensureOwner(getSaloon(category.getSaloonId()), currentUserId, admin);
        categoryRepository.deleteById(Id);
    }

    private Saloon getSaloon(Long saloonId) {
        if (saloonId == null || saloonId <= 0) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,
                    "A valid saloonId is required");
        }
        try {
            return saloonService.getSaloonById(saloonId);
        } catch (Exception exception) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,
                    "Saloon not found: " + saloonId, exception);
        }
    }

    private void ensureOwner(Saloon saloon, Long currentUserId, boolean admin) {
        if (!admin && !currentUserId.equals(saloon.getOwnerId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You can only manage categories for your own saloons");
        }
    }
}
