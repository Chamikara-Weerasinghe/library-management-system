package com.chamikara.librarymanagement.controller;

import com.chamikara.librarymanagement.dto.ReportDataDto;
import com.chamikara.librarymanagement.entity.Book;
import com.chamikara.librarymanagement.entity.Loan;
import com.chamikara.librarymanagement.entity.Member;
import com.chamikara.librarymanagement.enums.MemberStatus;
import com.chamikara.librarymanagement.service.BookService;
import com.chamikara.librarymanagement.service.CategoryService;
import com.chamikara.librarymanagement.service.LoanService;
import com.chamikara.librarymanagement.service.MemberService;
import com.chamikara.librarymanagement.util.CsvExportUtil;
import com.chamikara.librarymanagement.util.LoanConstants;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final LoanService loanService;
    private final CategoryService categoryService;

    public ReportController(LoanService loanService, CategoryService categoryService) {
        this.loanService = loanService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String reports(@RequestParam(required = false) LocalDate startDate,
                          @RequestParam(required = false) LocalDate endDate,
                          @RequestParam(required = false) Long categoryId,
                          @RequestParam(required = false) MemberStatus memberStatus,
                          Model model) {
        ReportDataDto reportData = loanService.getReportData(startDate, endDate, categoryId, memberStatus);
        model.addAttribute("report", reportData);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("memberStatus", memberStatus);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("pageTitle", "Reports");
        model.addAttribute("activePage", "reports");
        return "reports/index";
    }

    @GetMapping("/export/books")
    public void exportBooks(HttpServletResponse response,
                            BookService bookService) throws IOException {
        List<Book> books = bookService.searchBooks(null, null, null,
                PageRequest.of(0, 10000, Sort.by("title"))).getContent();
        CsvExportUtil.exportBooks(books, response);
    }

    @GetMapping("/export/members")
    public void exportMembers(HttpServletResponse response,
                              MemberService memberService) throws IOException {
        List<Member> members = memberService.searchMembers(null, null,
                PageRequest.of(0, 10000, Sort.by("fullName"))).getContent();
        CsvExportUtil.exportMembers(members, response);
    }

    @GetMapping("/export/loans")
    public void exportLoans(HttpServletResponse response,
                            @RequestParam(required = false) LocalDate startDate,
                            @RequestParam(required = false) LocalDate endDate,
                            @RequestParam(required = false) Long categoryId,
                            @RequestParam(required = false) MemberStatus memberStatus) throws IOException {
        List<Loan> loans = loanService.findLoansForExport(startDate, endDate, categoryId, memberStatus);
        CsvExportUtil.exportLoans(loans, response);
    }

    @GetMapping("/export/overdue")
    public void exportOverdue(HttpServletResponse response) throws IOException {
        List<Loan> overdueLoans = loanService.findOverdueLoans();
        CsvExportUtil.exportOverdueLoans(overdueLoans, response);
    }
}
