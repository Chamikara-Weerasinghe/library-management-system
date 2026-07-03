package com.chamikara.librarymanagement.controller;

import com.chamikara.librarymanagement.dto.CategoryFormDto;
import com.chamikara.librarymanagement.entity.Category;
import com.chamikara.librarymanagement.exception.BusinessRuleException;
import com.chamikara.librarymanagement.exception.DuplicateResourceException;
import com.chamikara.librarymanagement.service.CategoryService;
import com.chamikara.librarymanagement.repository.BookRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("pageTitle", "Categories");
        model.addAttribute("activePage", "categories");
        return "categories/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("categoryForm", new CategoryFormDto());
        model.addAttribute("pageTitle", "Add Category");
        model.addAttribute("activePage", "categories");
        return "categories/form";
    }

    @PostMapping("/add")
    public String add(@Valid @ModelAttribute("categoryForm") CategoryFormDto dto,
                      BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Add Category");
            model.addAttribute("activePage", "categories");
            return "categories/form";
        }
        try {
            categoryService.createCategory(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Category added successfully");
        } catch (DuplicateResourceException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("pageTitle", "Add Category");
            model.addAttribute("activePage", "categories");
            return "categories/form";
        }
        return "redirect:/categories";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model, BookRepository bookRepository) {
        Category category = categoryService.findById(id);
        model.addAttribute("category", category);
        model.addAttribute("bookCount", bookRepository.countByCategoryId(id));
        model.addAttribute("pageTitle", category.getName());
        model.addAttribute("activePage", "categories");
        return "categories/view";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Category category = categoryService.findById(id);
        CategoryFormDto dto = new CategoryFormDto();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setDescription(category.getDescription());
        model.addAttribute("categoryForm", dto);
        model.addAttribute("pageTitle", "Edit Category");
        model.addAttribute("activePage", "categories");
        return "categories/form";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id,
                       @Valid @ModelAttribute("categoryForm") CategoryFormDto dto,
                       BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Edit Category");
            model.addAttribute("activePage", "categories");
            return "categories/form";
        }
        try {
            categoryService.updateCategory(id, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Category updated successfully");
        } catch (DuplicateResourceException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("pageTitle", "Edit Category");
            model.addAttribute("activePage", "categories");
            return "categories/form";
        }
        return "redirect:/categories/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.deleteCategory(id);
            redirectAttributes.addFlashAttribute("successMessage", "Category deleted successfully");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/categories";
    }
}
