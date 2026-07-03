package com.chamikara.librarymanagement.service.impl;

import com.chamikara.librarymanagement.dto.CategoryFormDto;
import com.chamikara.librarymanagement.entity.Category;
import com.chamikara.librarymanagement.exception.BusinessRuleException;
import com.chamikara.librarymanagement.exception.DuplicateResourceException;
import com.chamikara.librarymanagement.exception.ResourceNotFoundException;
import com.chamikara.librarymanagement.repository.CategoryRepository;
import com.chamikara.librarymanagement.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return categoryRepository.findAllWithBooks();
    }

    @Override
    @Transactional(readOnly = true)
    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

    @Override
    public Category createCategory(CategoryFormDto dto) {
        if (categoryRepository.existsByName(dto.getName())) {
            throw new DuplicateResourceException("Category '" + dto.getName() + "' already exists");
        }
        Category category = new Category();
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        return categoryRepository.save(category);
    }

    @Override
    public Category updateCategory(Long id, CategoryFormDto dto) {
        Category category = findById(id);
        if (!category.getName().equals(dto.getName()) && categoryRepository.existsByName(dto.getName())) {
            throw new DuplicateResourceException("Category '" + dto.getName() + "' already exists");
        }
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        return categoryRepository.save(category);
    }

    @Override
    public void deleteCategory(Long id) {
        Category category = findById(id);
        if (category.getBookCount() > 0) {
            throw new BusinessRuleException("Cannot delete category that has books assigned to it");
        }
        categoryRepository.delete(category);
    }
}
