package com.chamikara.librarymanagement.service.impl;

import com.chamikara.librarymanagement.dto.*;
import com.chamikara.librarymanagement.entity.Book;
import com.chamikara.librarymanagement.entity.Loan;
import com.chamikara.librarymanagement.entity.Member;
import com.chamikara.librarymanagement.enums.LoanStatus;
import com.chamikara.librarymanagement.enums.MemberStatus;
import com.chamikara.librarymanagement.exception.BusinessRuleException;
import com.chamikara.librarymanagement.exception.ResourceNotFoundException;
import com.chamikara.librarymanagement.repository.BookRepository;
import com.chamikara.librarymanagement.repository.LoanRepository;
import com.chamikara.librarymanagement.repository.MemberRepository;
import com.chamikara.librarymanagement.service.LoanService;
import com.chamikara.librarymanagement.util.LoanConstants;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;

    public LoanServiceImpl(LoanRepository loanRepository,
                           BookRepository bookRepository,
                           MemberRepository memberRepository) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
    }

    @Override
    public Loan borrowBook(BorrowFormDto dto) {
        Member member = memberRepository.findById(dto.getMemberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found"));
        Book book = bookRepository.findById(dto.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));

        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new BusinessRuleException("Only active members can borrow books");
        }

        long activeLoans = loanRepository.countByMemberIdAndStatusIn(
                member.getId(), Arrays.asList(LoanStatus.BORROWED, LoanStatus.OVERDUE));
        if (activeLoans >= LoanConstants.MAX_ACTIVE_LOANS) {
            throw new BusinessRuleException("Member has reached the maximum of " + LoanConstants.MAX_ACTIVE_LOANS + " active loans");
        }

        if (book.getAvailableCopies() <= 0) {
            throw new BusinessRuleException("Book is not available for borrowing");
        }

        if (dto.getDueDate().isBefore(dto.getBorrowedDate())) {
            throw new BusinessRuleException("Due date cannot be earlier than borrowed date");
        }

        Loan loan = new Loan();
        loan.setMember(member);
        loan.setBook(book);
        loan.setBorrowedDate(dto.getBorrowedDate());
        loan.setDueDate(dto.getDueDate());
        loan.setNotes(dto.getNotes());
        loan.setStatus(LoanStatus.BORROWED);
        loan.setFineAmount(BigDecimal.ZERO);

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        book.updateStatus();
        bookRepository.save(book);

        return loanRepository.save(loan);
    }

    @Override
    public Loan returnBook(ReturnFormDto dto) {
        Loan loan = loanRepository.findById(dto.getLoanId())
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));

        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new BusinessRuleException("This book has already been returned");
        }

        LocalDate returnDate = LocalDate.now();
        BigDecimal fine = LoanConstants.calculateFine(loan.getDueDate(), returnDate);

        loan.setReturnedDate(returnDate);
        loan.setStatus(LoanStatus.RETURNED);
        loan.setFineAmount(fine);
        if (dto.getNotes() != null && !dto.getNotes().isBlank()) {
            loan.setNotes(dto.getNotes());
        }

        Book book = loan.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        book.updateStatus();
        bookRepository.save(book);

        return loanRepository.save(loan);
    }

    @Override
    @Transactional(readOnly = true)
    public Loan findById(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Loan> searchActiveLoans(String keyword, LoanStatus status,
                                        LocalDate fromDate, LocalDate toDate, Pageable pageable) {
        updateOverdueStatusesInternal();
        return loanRepository.searchActiveLoans(keyword, status, fromDate, toDate, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Loan> findOverdueLoans() {
        updateOverdueStatusesInternal();
        return loanRepository.findOverdueLoans(LocalDate.now());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Loan> searchActiveLoansList(String keyword) {
        updateOverdueStatusesInternal();
        return loanRepository.searchActiveLoansList(keyword);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Loan> findRecentLoans() {
        return loanRepository.findTop10ByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Loan> findMemberLoans(Long memberId) {
        return loanRepository.findByMemberIdOrderByBorrowedDateDesc(memberId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Loan> findMemberActiveLoans(Long memberId) {
        return loanRepository.findByMemberIdOrderByBorrowedDateDesc(memberId).stream()
                .filter(l -> l.getStatus() == LoanStatus.BORROWED || l.getStatus() == LoanStatus.OVERDUE)
                .collect(Collectors.toList());
    }

    @Override
    public void updateOverdueStatuses() {
        updateOverdueStatusesInternal();
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardStatsDto getDashboardStats() {
        updateOverdueStatusesInternal();
        DashboardStatsDto stats = new DashboardStatsDto();
        stats.setTotalBooks(bookRepository.count());
        stats.setTotalCopies(bookRepository.sumTotalCopies());
        stats.setAvailableCopies(bookRepository.sumAvailableCopies());
        stats.setTotalMembers(memberRepository.count());
        stats.setActiveMembers(memberRepository.countByStatus(MemberStatus.ACTIVE));
        stats.setBorrowedBooks(loanRepository.countByStatus(LoanStatus.BORROWED) +
                loanRepository.countByStatus(LoanStatus.OVERDUE));
        stats.setOverdueBooks(loanRepository.findOverdueLoans(LocalDate.now()).size());
        stats.setReturnedToday(loanRepository.countReturnedToday(LocalDate.now()));
        java.math.BigDecimal collectedFines = loanRepository.sumCollectedFines();
        stats.setCollectedFines(collectedFines != null ? collectedFines : java.math.BigDecimal.ZERO);
        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public ReportDataDto getReportData(LocalDate startDate, LocalDate endDate,
                                       Long categoryId, MemberStatus memberStatus) {
        updateOverdueStatusesInternal();
        ReportDataDto report = new ReportDataDto();

        List<Object[]> categoryData = bookRepository.countBooksByCategory();
        for (Object[] row : categoryData) {
            report.getBooksByCategory().add(new ReportDataDto.CategoryCountDto((String) row[0], (Long) row[1]));
        }

        List<Object[]> mostBorrowed = loanRepository.findMostBorrowedBooks(PageRequest.of(0, 10));
        for (Object[] row : mostBorrowed) {
            report.getMostBorrowedBooks().add(new ReportDataDto.BookCountDto((String) row[0], (Long) row[1]));
        }

        List<Object[]> topMembers = loanRepository.findTopBorrowingMembers(PageRequest.of(0, 10));
        for (Object[] row : topMembers) {
            report.getTopBorrowingMembers().add(new ReportDataDto.MemberLoanCountDto(
                    (String) row[0], (String) row[1], (Long) row[2]));
        }

        List<Object[]> monthlyBorrow = loanRepository.countMonthlyBorrowings(startDate, endDate);
        for (Object[] row : monthlyBorrow) {
            report.getMonthlyBorrowings().add(new ReportDataDto.MonthlyCountDto(
                    ((Number) row[0]).intValue(), (Long) row[1]));
        }

        List<Object[]> monthlyReturn = loanRepository.countMonthlyReturns(startDate, endDate);
        for (Object[] row : monthlyReturn) {
            report.getMonthlyReturns().add(new ReportDataDto.MonthlyCountDto(
                    ((Number) row[0]).intValue(), (Long) row[1]));
        }

        report.setOverdueLoans(loanRepository.findOverdueLoans(LocalDate.now()).size());
        report.setTotalCollectedFines(loanRepository.sumCollectedFines());
        report.setTotalOutstandingFines(calculateOutstandingFines());

        return report;
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveLoans() {
        return loanRepository.countByStatus(LoanStatus.BORROWED) +
                loanRepository.countByStatus(LoanStatus.OVERDUE);
    }

    @Override
    @Transactional(readOnly = true)
    public long countOverdueLoans() {
        return loanRepository.findOverdueLoans(LocalDate.now()).size();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Loan> findLoansForExport(LocalDate startDate, LocalDate endDate,
                                         Long categoryId, MemberStatus memberStatus) {
        return loanRepository.findLoansForReport(startDate, endDate, categoryId, memberStatus);
    }

    private void updateOverdueStatusesInternal() {
        List<Loan> overdueLoans = loanRepository.findOverdueLoans(LocalDate.now());
        for (Loan loan : overdueLoans) {
            if (loan.getStatus() != LoanStatus.OVERDUE) {
                loan.setStatus(LoanStatus.OVERDUE);
                loan.setFineAmount(LoanConstants.calculateFine(loan.getDueDate(), LocalDate.now()));
                loanRepository.save(loan);
            } else {
                loan.setFineAmount(LoanConstants.calculateFine(loan.getDueDate(), LocalDate.now()));
                loanRepository.save(loan);
            }
        }
    }

    private BigDecimal calculateOutstandingFines() {
        List<Loan> overdueLoans = loanRepository.findOverdueLoans(LocalDate.now());
        BigDecimal total = BigDecimal.ZERO;
        for (Loan loan : overdueLoans) {
            total = total.add(LoanConstants.calculateFine(loan.getDueDate(), LocalDate.now()));
        }
        return total;
    }
}
