package com.chamikara.librarymanagement.controller;

import com.chamikara.librarymanagement.dto.DashboardStatsDto;
import com.chamikara.librarymanagement.entity.Book;
import com.chamikara.librarymanagement.entity.Loan;
import com.chamikara.librarymanagement.entity.Member;
import com.chamikara.librarymanagement.entity.User;
import com.chamikara.librarymanagement.service.BookService;
import com.chamikara.librarymanagement.service.LoanService;
import com.chamikara.librarymanagement.service.MemberService;
import com.chamikara.librarymanagement.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
public class DashboardController {

    private final LoanService loanService;
    private final BookService bookService;
    private final MemberService memberService;
    private final UserService userService;

    public DashboardController(LoanService loanService, BookService bookService,
                               MemberService memberService, UserService userService) {
        this.loanService = loanService;
        this.bookService = bookService;
        this.memberService = memberService;
        this.userService = userService;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model, Authentication authentication) {
        loanService.updateOverdueStatuses();
        DashboardStatsDto stats = loanService.getDashboardStats();
        List<Book> recentBooks = bookService.findRecentBooks();
        List<Member> recentMembers = memberService.findRecentMembers();
        List<Loan> recentLoans = loanService.findRecentLoans();
        List<Loan> overdueLoans = loanService.findOverdueLoans();

        User user = userService.findByEmail(authentication.getName());
        model.addAttribute("stats", stats);
        model.addAttribute("recentBooks", recentBooks);
        model.addAttribute("recentMembers", recentMembers);
        model.addAttribute("recentLoans", recentLoans);
        model.addAttribute("overdueLoans", overdueLoans);
        model.addAttribute("currentDate", LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")));
        model.addAttribute("staffName", user != null ? user.getFullName() : authentication.getName());
        model.addAttribute("pageTitle", "Dashboard");
        model.addAttribute("activePage", "dashboard");
        return "dashboard/index";
    }
}
