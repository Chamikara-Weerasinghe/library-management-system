package com.chamikara.librarymanagement.service;

import com.chamikara.librarymanagement.dto.BorrowFormDto;
import com.chamikara.librarymanagement.dto.DashboardStatsDto;
import com.chamikara.librarymanagement.dto.ReportDataDto;
import com.chamikara.librarymanagement.dto.ReturnFormDto;
import com.chamikara.librarymanagement.entity.Loan;
import com.chamikara.librarymanagement.enums.LoanStatus;
import com.chamikara.librarymanagement.enums.MemberStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface LoanService {

    Loan borrowBook(BorrowFormDto dto);

    Loan returnBook(ReturnFormDto dto);

    Loan findById(Long id);

    Page<Loan> searchActiveLoans(String keyword, LoanStatus status,
                                 LocalDate fromDate, LocalDate toDate, Pageable pageable);

    List<Loan> findOverdueLoans();

    List<Loan> searchActiveLoansList(String keyword);

    List<Loan> findRecentLoans();

    List<Loan> findMemberLoans(Long memberId);

    List<Loan> findMemberActiveLoans(Long memberId);

    void updateOverdueStatuses();

    DashboardStatsDto getDashboardStats();

    ReportDataDto getReportData(LocalDate startDate, LocalDate endDate,
                                Long categoryId, MemberStatus memberStatus);

    long countActiveLoans();

    List<Loan> findLoansForExport(LocalDate startDate, LocalDate endDate,
                                  Long categoryId, MemberStatus memberStatus);

    long countOverdueLoans();
}
