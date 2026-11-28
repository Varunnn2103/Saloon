package com.varun.saloon.category.service;

import com.varun.saloon.category.dto.CategoryDTO;
import com.varun.saloon.category.model.Category;
import com.varun.saloon.saloon.dto.SaloonDTO;

import java.util.Set;

public interface CategoryService {

    Category saveCategory(Category category, SaloonDTO saloonDTO, Long currentUserId, boolean admin);

    Set<Category> getAllCategoriesBySaloonId(Long id);

    Category getCategoryById(Long id) throws Exception;

    void deleteCategoryById(Long id, Long currentUserId, boolean admin) throws Exception;
}
