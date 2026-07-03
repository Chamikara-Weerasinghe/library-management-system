package com.chamikara.librarymanagement.controller;

import com.chamikara.librarymanagement.dto.BorrowFormDto;
import com.chamikara.librarymanagement.dto.ReturnFormDto;
import com.chamikara.librarymanagement.entity.Book;
import com.chamikara.librarymanagement.entity.Loan;
import com.chamikara.librarymanagement.entity.Member;
import com.chamikara.librarymanagement.enums.LoanStatus;
import com.chamikara.librarymanagement.exception.BusinessRuleException;
import com.chamikara.librarymanagement.service.BookService;
import com.chamikara.librarymanagement.service.LoanService;
import com.chamikara.librarymanagement.service.MemberService;
import com.chamikara.librarymanagement.util.LoanConstants;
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

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/loans")
public class LoanController {

    private final LoanService loanService;
    private final MemberService memberService;
    private final BookService bookService;

    public LoanController(LoanService loanService, MemberService memberService, BookService bookService) {
        this.loanService = loanService;
        this.memberService = memberService;
        this.bookService = bookService;
    }

    @GetMapping("/borrow")
    public String borrowForm(Model model) {
        BorrowFormDto dto = new BorrowFormDto();
        dto.setBorrowedDate(LocalDate.now());
        dto.setDueDate(LocalDate.now().plusDays(LoanConstants.DEFAULT_BORROW_DAYS));
        model.addAttribute("borrowForm", dto);
        model.addAttribute("pageTitle", "Borrow a Book");
        model.addAttribute("activePage", "borrow");
        return "loans/borrow";
    }

    @PostMapping("/borrow")
    public String borrow(@Valid @ModelAttribute("borrowForm") BorrowFormDto dto,
                         BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Borrow a Book");
            model.addAttribute("activePage", "borrow");
            return "loans/borrow";
        }
        try {
            Loan loan = loanService.borrowBook(dto);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Book borrowed successfully. Record ID: " + loan.getId());
            redirectAttributes.addFlashAttribute("loanId", loan.getId());
            return "redirect:/loans/borrow";
        } catch (BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("pageTitle", "Borrow a Book");
            model.addAttribute("activePage", "borrow");
            return "loans/borrow";
        }
    }

    @GetMapping("/search-members")
    @ResponseBody
    public List<Member> searchMembers(@RequestParam(required = false) String q) {
        return memberService.searchActiveMembers(q);
    }

    @GetMapping("/search-books")
    @ResponseBody
    public List<Book> searchBooks(@RequestParam(required = false) String q) {
        return bookService.searchAvailableBooks(q);
    }

    @GetMapping("/active")
    public String activeLoans(@RequestParam(required = false) String keyword,
                              @RequestParam(required = false) LoanStatus status,
                              @RequestParam(required = false) LocalDate fromDate,
                              @RequestParam(required = false) LocalDate toDate,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size,
                              @RequestParam(defaultValue = "dueDate") String sortBy,
                              @RequestParam(defaultValue = "asc") String sortDir,
                              Model model) {
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Loan> loans = loanService.searchActiveLoans(keyword, status, fromDate, toDate, pageable);

        model.addAttribute("loans", loans);
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("pageTitle", "Borrowed Books");
        model.addAttribute("activePage", "active-loans");
        return "loans/active";
    }

    @GetMapping("/{id}")
    public String viewLoan(@PathVariable Long id, Model model) {
        Loan loan = loanService.findById(id);
        model.addAttribute("loan", loan);
        model.addAttribute("overdueDays", loan.getOverdueDays());
        model.addAttribute("fine", LoanConstants.calculateFine(loan.getDueDate(), loan.getReturnedDate()));
        model.addAttribute("pageTitle", "Borrowing Details");
        model.addAttribute("activePage", "active-loans");
        return "loans/view";
    }

    @GetMapping("/return")
    public String returnForm(@RequestParam(required = false) String keyword, Model model) {
        List<Loan> activeLoans = loanService.searchActiveLoansList(keyword);
        model.addAttribute("activeLoans", activeLoans);
        model.addAttribute("keyword", keyword);
        model.addAttribute("returnForm", new ReturnFormDto());
        model.addAttribute("pageTitle", "Return a Book");
        model.addAttribute("activePage", "return");
        return "loans/return";
    }

    @GetMapping("/return/{id}")
    public String returnDetails(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Loan loan = loanService.findById(id);
        if (loan.getStatus() == LoanStatus.RETURNED) {
            redirectAttributes.addFlashAttribute("errorMessage", "This book has already been returned");
            return "redirect:/loans/return";
        }
        ReturnFormDto dto = new ReturnFormDto();
        dto.setLoanId(id);
        model.addAttribute("loan", loan);
        model.addAttribute("returnForm", dto);
        model.addAttribute("overdueDays", loan.getOverdueDays());
        model.addAttribute("fine", LoanConstants.calculateFine(loan.getDueDate(), LocalDate.now()));
        model.addAttribute("pageTitle", "Confirm Return");
        model.addAttribute("activePage", "return");
        return "loans/return-confirm";
    }

    @PostMapping("/return")
    public String processReturn(@Valid @ModelAttribute("returnForm") ReturnFormDto dto,
                                BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "redirect:/loans/return/" + dto.getLoanId();
        }
        try {
            Loan loan = loanService.returnBook(dto);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Book returned successfully. Fine: Rs. " + String.format("%.2f", loan.getFineAmount()));
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/loans/return";
    }

    @GetMapping("/overdue")
    public String overdueLoans(Model model) {
        List<Loan> overdueLoans = loanService.findOverdueLoans();
        java.math.BigDecimal totalFines = java.math.BigDecimal.ZERO;
        long maxOverdue = 0;
        for (Loan loan : overdueLoans) {
            totalFines = totalFines.add(loan.getFineAmount() != null ? loan.getFineAmount() : java.math.BigDecimal.ZERO);
            if (loan.getOverdueDays() > maxOverdue) {
                maxOverdue = loan.getOverdueDays();
            }
        }
        model.addAttribute("overdueLoans", overdueLoans);
        model.addAttribute("totalOutstandingFines", totalFines);
        model.addAttribute("maxOverdueDays", maxOverdue);
        model.addAttribute("pageTitle", "Overdue Books");
        model.addAttribute("activePage", "overdue");
        return "loans/overdue";
    }
}
