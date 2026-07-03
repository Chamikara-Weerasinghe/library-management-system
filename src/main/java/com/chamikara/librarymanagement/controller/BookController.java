package com.chamikara.librarymanagement.controller;

import com.chamikara.librarymanagement.dto.BookFormDto;
import com.chamikara.librarymanagement.entity.Book;
import com.chamikara.librarymanagement.enums.BookStatus;
import com.chamikara.librarymanagement.exception.BusinessRuleException;
import com.chamikara.librarymanagement.exception.DuplicateResourceException;
import com.chamikara.librarymanagement.exception.ResourceNotFoundException;
import com.chamikara.librarymanagement.service.BookService;
import com.chamikara.librarymanagement.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;
    private final CategoryService categoryService;

    public BookController(BookService bookService, CategoryService categoryService) {
        this.bookService = bookService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(required = false) BookStatus status,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(defaultValue = "createdAt") String sortBy,
                       @RequestParam(defaultValue = "desc") String sortDir,
                       Model model) {
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Book> books = bookService.searchBooks(keyword, categoryId, status, pageable);

        model.addAttribute("books", books);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("status", status);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("pageTitle", "Books");
        model.addAttribute("activePage", "books");
        return "books/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("bookForm", new BookFormDto());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("pageTitle", "Add Book");
        model.addAttribute("activePage", "books");
        return "books/form";
    }

    @PostMapping("/add")
    public String add(@Valid @ModelAttribute("bookForm") BookFormDto dto,
                      BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("pageTitle", "Add Book");
            model.addAttribute("activePage", "books");
            return "books/form";
        }
        try {
            bookService.createBook(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Book added successfully");
        } catch (DuplicateResourceException | BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("pageTitle", "Add Book");
            model.addAttribute("activePage", "books");
            return "books/form";
        }
        return "redirect:/books";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        Book book = bookService.findById(id);
        model.addAttribute("book", book);
        model.addAttribute("pageTitle", book.getTitle());
        model.addAttribute("activePage", "books");
        return "books/view";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Book book = bookService.findById(id);
        BookFormDto dto = new BookFormDto();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setIsbn(book.getIsbn());
        dto.setAuthor(book.getAuthor());
        dto.setPublisher(book.getPublisher());
        dto.setPublishedYear(book.getPublishedYear());
        dto.setCategoryId(book.getCategory().getId());
        dto.setTotalCopies(book.getTotalCopies());
        dto.setAvailableCopies(book.getAvailableCopies());
        dto.setShelfLocation(book.getShelfLocation());
        dto.setDescription(book.getDescription());

        model.addAttribute("bookForm", dto);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("pageTitle", "Edit Book");
        model.addAttribute("activePage", "books");
        return "books/form";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id,
                       @Valid @ModelAttribute("bookForm") BookFormDto dto,
                       BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("pageTitle", "Edit Book");
            model.addAttribute("activePage", "books");
            return "books/form";
        }
        try {
            bookService.updateBook(id, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Book updated successfully");
        } catch (DuplicateResourceException | BusinessRuleException | ResourceNotFoundException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("pageTitle", "Edit Book");
            model.addAttribute("activePage", "books");
            return "books/form";
        }
        return "redirect:/books/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            bookService.deleteBook(id);
            redirectAttributes.addFlashAttribute("successMessage", "Book deleted successfully");
        } catch (BusinessRuleException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/books";
    }
}
