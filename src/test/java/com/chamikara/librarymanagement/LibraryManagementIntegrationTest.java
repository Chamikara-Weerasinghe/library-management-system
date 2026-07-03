package com.chamikara.librarymanagement;

import com.chamikara.librarymanagement.dto.BookFormDto;
import com.chamikara.librarymanagement.dto.BorrowFormDto;
import com.chamikara.librarymanagement.dto.MemberFormDto;
import com.chamikara.librarymanagement.dto.ReturnFormDto;
import com.chamikara.librarymanagement.entity.Book;
import com.chamikara.librarymanagement.entity.Category;
import com.chamikara.librarymanagement.entity.Loan;
import com.chamikara.librarymanagement.entity.Member;
import com.chamikara.librarymanagement.enums.BookStatus;
import com.chamikara.librarymanagement.enums.LoanStatus;
import com.chamikara.librarymanagement.enums.MemberStatus;
import com.chamikara.librarymanagement.exception.BusinessRuleException;
import com.chamikara.librarymanagement.repository.CategoryRepository;
import com.chamikara.librarymanagement.service.BookService;
import com.chamikara.librarymanagement.service.LoanService;
import com.chamikara.librarymanagement.service.MemberService;
import com.chamikara.librarymanagement.util.LoanConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class LibraryManagementIntegrationTest {

    @Autowired
    private BookService bookService;

    @Autowired
    private MemberService memberService;

    @Autowired
    private LoanService loanService;

    @Autowired
    private CategoryRepository categoryRepository;

    private Category category;
    private Book book;
    private Member member;

    @BeforeEach
    void setUp() {
        category = new Category();
        category.setName("Test Category");
        category.setDescription("For testing");
        category = categoryRepository.save(category);

        BookFormDto bookDto = new BookFormDto();
        bookDto.setTitle("Test Book");
        bookDto.setIsbn("978-0000000001");
        bookDto.setAuthor("Test Author");
        bookDto.setPublisher("Test Publisher");
        bookDto.setPublishedYear(2020);
        bookDto.setCategoryId(category.getId());
        bookDto.setTotalCopies(5);
        bookDto.setAvailableCopies(5);
        bookDto.setShelfLocation("T-001");
        book = bookService.createBook(bookDto);

        MemberFormDto memberDto = new MemberFormDto();
        memberDto.setFullName("Test Member");
        memberDto.setEmail("test@example.com");
        memberDto.setPhoneNumber("+94770000000");
        memberDto.setAddress("Test Address");
        memberDto.setJoinedDate(LocalDate.now());
        memberDto.setStatus(MemberStatus.ACTIVE);
        member = memberService.createMember(memberDto);
    }

    @Test
    void createBook_shouldSucceed() {
        assertNotNull(book.getId());
        assertEquals("Test Book", book.getTitle());
        assertEquals(BookStatus.AVAILABLE, book.getStatus());
    }

    @Test
    void createMember_shouldGenerateMembershipNumber() {
        assertNotNull(member.getMembershipNumber());
        assertTrue(member.getMembershipNumber().startsWith("MEM-"));
    }

    @Test
    void borrowBook_shouldReduceAvailableCopies() {
        BorrowFormDto dto = new BorrowFormDto();
        dto.setMemberId(member.getId());
        dto.setBookId(book.getId());
        dto.setBorrowedDate(LocalDate.now());
        dto.setDueDate(LocalDate.now().plusDays(14));

        Loan loan = loanService.borrowBook(dto);

        assertNotNull(loan.getId());
        assertEquals(LoanStatus.BORROWED, loan.getStatus());
        Book updatedBook = bookService.findById(book.getId());
        assertEquals(4, updatedBook.getAvailableCopies());
    }

    @Test
    void returnBook_shouldIncreaseAvailableCopies() {
        BorrowFormDto borrowDto = new BorrowFormDto();
        borrowDto.setMemberId(member.getId());
        borrowDto.setBookId(book.getId());
        borrowDto.setBorrowedDate(LocalDate.now());
        borrowDto.setDueDate(LocalDate.now().plusDays(14));
        Loan loan = loanService.borrowBook(borrowDto);

        ReturnFormDto returnDto = new ReturnFormDto();
        returnDto.setLoanId(loan.getId());
        Loan returned = loanService.returnBook(returnDto);

        assertEquals(LoanStatus.RETURNED, returned.getStatus());
        assertNotNull(returned.getReturnedDate());
        Book updatedBook = bookService.findById(book.getId());
        assertEquals(5, updatedBook.getAvailableCopies());
    }

    @Test
    void borrowBook_unavailableBook_shouldThrowException() {
        BookFormDto updateDto = new BookFormDto();
        updateDto.setTitle(book.getTitle());
        updateDto.setIsbn(book.getIsbn());
        updateDto.setAuthor(book.getAuthor());
        updateDto.setPublisher(book.getPublisher());
        updateDto.setPublishedYear(book.getPublishedYear());
        updateDto.setCategoryId(category.getId());
        updateDto.setTotalCopies(5);
        updateDto.setAvailableCopies(0);
        updateDto.setShelfLocation(book.getShelfLocation());
        bookService.updateBook(book.getId(), updateDto);

        BorrowFormDto dto = new BorrowFormDto();
        dto.setMemberId(member.getId());
        dto.setBookId(book.getId());
        dto.setBorrowedDate(LocalDate.now());
        dto.setDueDate(LocalDate.now().plusDays(14));

        assertThrows(BusinessRuleException.class, () -> loanService.borrowBook(dto));
    }

    @Test
    void maxActiveLoans_shouldThrowException() {
        for (int i = 0; i < 3; i++) {
            BookFormDto bookDto = new BookFormDto();
            bookDto.setTitle("Book " + i);
            bookDto.setIsbn("978-000000000" + (i + 2));
            bookDto.setAuthor("Author");
            bookDto.setCategoryId(category.getId());
            bookDto.setTotalCopies(1);
            bookDto.setAvailableCopies(1);
            Book b = bookService.createBook(bookDto);

            BorrowFormDto dto = new BorrowFormDto();
            dto.setMemberId(member.getId());
            dto.setBookId(b.getId());
            dto.setBorrowedDate(LocalDate.now());
            dto.setDueDate(LocalDate.now().plusDays(14));
            loanService.borrowBook(dto);
        }

        BookFormDto extraBook = new BookFormDto();
        extraBook.setTitle("Extra Book");
        extraBook.setIsbn("978-0000000099");
        extraBook.setAuthor("Author");
        extraBook.setCategoryId(category.getId());
        extraBook.setTotalCopies(1);
        extraBook.setAvailableCopies(1);
        Book extra = bookService.createBook(extraBook);

        BorrowFormDto dto = new BorrowFormDto();
        dto.setMemberId(member.getId());
        dto.setBookId(extra.getId());
        dto.setBorrowedDate(LocalDate.now());
        dto.setDueDate(LocalDate.now().plusDays(14));

        assertThrows(BusinessRuleException.class, () -> loanService.borrowBook(dto));
    }

    @Test
    void returnBook_twice_shouldThrowException() {
        BorrowFormDto borrowDto = new BorrowFormDto();
        borrowDto.setMemberId(member.getId());
        borrowDto.setBookId(book.getId());
        borrowDto.setBorrowedDate(LocalDate.now());
        borrowDto.setDueDate(LocalDate.now().plusDays(14));
        Loan loan = loanService.borrowBook(borrowDto);

        ReturnFormDto returnDto = new ReturnFormDto();
        returnDto.setLoanId(loan.getId());
        loanService.returnBook(returnDto);

        assertThrows(BusinessRuleException.class, () -> loanService.returnBook(returnDto));
    }

    @Test
    void fineCalculation_shouldCalculateCorrectly() {
        LocalDate dueDate = LocalDate.now().minusDays(5);
        BigDecimal fine = LoanConstants.calculateFine(dueDate, LocalDate.now());
        assertEquals(new BigDecimal("250.00"), fine);
    }

    @Test
    void fineCalculation_noOverdue_shouldBeZero() {
        LocalDate dueDate = LocalDate.now().plusDays(5);
        BigDecimal fine = LoanConstants.calculateFine(dueDate, LocalDate.now());
        assertEquals(BigDecimal.ZERO, fine);
    }
}
