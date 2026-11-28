package com.Varun.Service;

import com.Varun.DTO.SaloonDTO;
import com.Varun.Model.Category;

import java.util.Set;

public interface categoryService {

    Category saveCategory(Category category, SaloonDTO saloonDTO, Long currentUserId, boolean admin);
    Set<Category> gellAllCategoriesBySaloonId(Long Id);
    Category getCategoryById(Long Id) throws Exception;
    void deleteCategoryById(Long Id, Long currentUserId, boolean admin) throws Exception;
}
