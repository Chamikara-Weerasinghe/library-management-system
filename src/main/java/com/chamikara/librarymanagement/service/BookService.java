package com.chamikara.librarymanagement.service;

import com.chamikara.librarymanagement.dto.BookFormDto;
import com.chamikara.librarymanagement.entity.Book;
import com.chamikara.librarymanagement.enums.BookStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BookService {

    Page<Book> searchBooks(String keyword, Long categoryId, BookStatus status, Pageable pageable);

    Book findById(Long id);

    Book createBook(BookFormDto dto);

    Book updateBook(Long id, BookFormDto dto);

    void deleteBook(Long id);

    List<Book> findRecentBooks();

    List<Book> searchAvailableBooks(String keyword);

    long countTotalBooks();

    long countTotalCopies();

    long countAvailableCopies();
}
