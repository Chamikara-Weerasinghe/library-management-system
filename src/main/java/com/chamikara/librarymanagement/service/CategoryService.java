package com.chamikara.librarymanagement.service;

import com.chamikara.librarymanagement.dto.CategoryFormDto;
import com.chamikara.librarymanagement.entity.Category;

import java.util.List;

public interface CategoryService {

    List<Category> findAll();

    Category findById(Long id);

    Category createCategory(CategoryFormDto dto);

    Category updateCategory(Long id, CategoryFormDto dto);

    void deleteCategory(Long id);
}
