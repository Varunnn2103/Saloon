package com.varun.saloon.category.service;

import com.varun.saloon.category.model.Category;
import com.varun.saloon.category.repository.CategoryRepository;
import com.varun.saloon.saloon.dto.SaloonDTO;
import com.varun.saloon.saloon.model.Saloon;
import com.varun.saloon.saloon.service.SaloonService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final SaloonService saloonService;

    @Override
    @CacheEvict(value = "categories", allEntries = true)
    public Category saveCategory(Category category, SaloonDTO saloonDTO, Long currentUserId, boolean admin) {
        Saloon saloon = getSaloon(saloonDTO.getId());
        ensureOwner(saloon, currentUserId, admin);
        Category newCategory = new Category();
        newCategory.setName(category.getName());
        newCategory.setSaloonId(saloon.getId());
        newCategory.setImage(category.getImage());
        return categoryRepository.save(newCategory);
    }

    @Override
    @Cacheable(value = "categories", key = "'saloon_' + #id")
    public Set<Category> getAllCategoriesBySaloonId(Long id) {
        return categoryRepository.findBySaloonId(id);
    }

    @Override
    @Cacheable(value = "categories", key = "#id")
    public Category getCategoryById(Long id) throws Exception {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found: " + id));
    }

    @Override
    @CacheEvict(value = "categories", allEntries = true)
    public void deleteCategoryById(Long id, Long currentUserId, boolean admin) throws Exception {
        Category category = getCategoryById(id);
        ensureOwner(getSaloon(category.getSaloonId()), currentUserId, admin);
        categoryRepository.deleteById(id);
    }

    private Saloon getSaloon(Long saloonId) {
        if (saloonId == null || saloonId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid saloonId is required");
        }
        try {
            return saloonService.getSaloonById(saloonId);
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Saloon not found: " + saloonId, exception);
        }
    }

    private void ensureOwner(Saloon saloon, Long currentUserId, boolean admin) {
        if (!admin && !currentUserId.equals(saloon.getOwnerId())) {
            throw new AccessDeniedException("You can only manage categories for your own saloons");
        }
    }
}
