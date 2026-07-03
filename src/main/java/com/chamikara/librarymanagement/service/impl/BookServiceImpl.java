package com.chamikara.librarymanagement.service.impl;

import com.chamikara.librarymanagement.dto.BookFormDto;
import com.chamikara.librarymanagement.entity.Book;
import com.chamikara.librarymanagement.entity.Category;
import com.chamikara.librarymanagement.enums.BookStatus;
import com.chamikara.librarymanagement.enums.LoanStatus;
import com.chamikara.librarymanagement.exception.BusinessRuleException;
import com.chamikara.librarymanagement.exception.DuplicateResourceException;
import com.chamikara.librarymanagement.exception.ResourceNotFoundException;
import com.chamikara.librarymanagement.repository.BookRepository;
import com.chamikara.librarymanagement.repository.CategoryRepository;
import com.chamikara.librarymanagement.repository.LoanRepository;
import com.chamikara.librarymanagement.service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
@Transactional
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final LoanRepository loanRepository;

    public BookServiceImpl(BookRepository bookRepository,
                           CategoryRepository categoryRepository,
                           LoanRepository loanRepository) {
        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;
        this.loanRepository = loanRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Book> searchBooks(String keyword, Long categoryId, BookStatus status, Pageable pageable) {
        return bookRepository.searchBooks(keyword, categoryId, status, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Book findById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
    }

    @Override
    public Book createBook(BookFormDto dto) {
        if (bookRepository.existsByIsbn(dto.getIsbn())) {
            throw new DuplicateResourceException("A book with ISBN " + dto.getIsbn() + " already exists");
        }
        validateCopies(dto);
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        Book book = mapToEntity(new Book(), dto, category);
        return bookRepository.save(book);
    }

    @Override
    public Book updateBook(Long id, BookFormDto dto) {
        Book book = findById(id);
        if (!book.getIsbn().equals(dto.getIsbn()) && bookRepository.existsByIsbn(dto.getIsbn())) {
            throw new DuplicateResourceException("A book with ISBN " + dto.getIsbn() + " already exists");
        }
        validateCopies(dto);
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        mapToEntity(book, dto, category);
        return bookRepository.save(book);
    }

    @Override
    public void deleteBook(Long id) {
        Book book = findById(id);
        if (loanRepository.existsByBookIdAndStatusIn(id, Arrays.asList(LoanStatus.BORROWED, LoanStatus.OVERDUE))) {
            throw new BusinessRuleException("Cannot delete book with active loans");
        }
        bookRepository.delete(book);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> findRecentBooks() {
        return bookRepository.findTop5ByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> searchAvailableBooks(String keyword) {
        return bookRepository.searchAvailableBooks(keyword);
    }

    @Override
    @Transactional(readOnly = true)
    public long countTotalBooks() {
        return bookRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countTotalCopies() {
        return bookRepository.sumTotalCopies();
    }

    @Override
    @Transactional(readOnly = true)
    public long countAvailableCopies() {
        return bookRepository.sumAvailableCopies();
    }

    private void validateCopies(BookFormDto dto) {
        if (dto.getTotalCopies() < 0) {
            throw new BusinessRuleException("Total copies cannot be negative");
        }
        if (dto.getAvailableCopies() < 0) {
            throw new BusinessRuleException("Available copies cannot be negative");
        }
        if (dto.getAvailableCopies() > dto.getTotalCopies()) {
            throw new BusinessRuleException("Available copies cannot exceed total copies");
        }
    }

    private Book mapToEntity(Book book, BookFormDto dto, Category category) {
        book.setTitle(dto.getTitle());
        book.setIsbn(dto.getIsbn());
        book.setAuthor(dto.getAuthor());
        book.setPublisher(dto.getPublisher());
        book.setPublishedYear(dto.getPublishedYear());
        book.setCategory(category);
        book.setTotalCopies(dto.getTotalCopies());
        book.setAvailableCopies(dto.getAvailableCopies());
        book.setShelfLocation(dto.getShelfLocation());
        book.setDescription(dto.getDescription());
        book.updateStatus();
        return book;
    }
}
