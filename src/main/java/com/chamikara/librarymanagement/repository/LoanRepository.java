package com.chamikara.librarymanagement.repository;

import com.chamikara.librarymanagement.entity.Loan;
import com.chamikara.librarymanagement.enums.LoanStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {

    long countByStatus(LoanStatus status);

    long countByMemberIdAndStatusIn(Long memberId, List<LoanStatus> statuses);

    boolean existsByBookIdAndStatusIn(Long bookId, List<LoanStatus> statuses);

    boolean existsByMemberIdAndStatusIn(Long memberId, List<LoanStatus> statuses);

    List<Loan> findByMemberIdOrderByBorrowedDateDesc(Long memberId);

    @Query("SELECT l FROM Loan l WHERE l.status IN ('BORROWED', 'OVERDUE') AND " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(l.book.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(l.member.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(l.member.membershipNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:status IS NULL OR l.status = :status) AND " +
           "(:fromDate IS NULL OR l.borrowedDate >= :fromDate) AND " +
           "(:toDate IS NULL OR l.borrowedDate <= :toDate)")
    Page<Loan> searchActiveLoans(@Param("keyword") String keyword,
                                 @Param("status") LoanStatus status,
                                 @Param("fromDate") LocalDate fromDate,
                                 @Param("toDate") LocalDate toDate,
                                 Pageable pageable);

    @Query("SELECT l FROM Loan l WHERE l.status IN ('BORROWED', 'OVERDUE') AND l.dueDate < :today")
    List<Loan> findOverdueLoans(@Param("today") LocalDate today);

    @Query("SELECT l FROM Loan l WHERE l.status IN ('BORROWED', 'OVERDUE') ORDER BY l.dueDate ASC")
    List<Loan> findAllActiveLoans();

    @Query("SELECT l FROM Loan l WHERE l.status IN ('BORROWED', 'OVERDUE') AND " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(l.book.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(l.member.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(l.member.membershipNumber) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Loan> searchActiveLoansList(@Param("keyword") String keyword);

    List<Loan> findTop10ByOrderByCreatedAtDesc();

    @Query("SELECT COUNT(l) FROM Loan l WHERE l.returnedDate = :date AND l.status = 'RETURNED'")
    long countReturnedToday(@Param("date") LocalDate date);

    @Query("SELECT l.book.title, COUNT(l) FROM Loan l GROUP BY l.book.title ORDER BY COUNT(l) DESC")
    List<Object[]> findMostBorrowedBooks(Pageable pageable);

    @Query("SELECT l.member.fullName, l.member.membershipNumber, COUNT(l) FROM Loan l " +
           "GROUP BY l.member.id, l.member.fullName, l.member.membershipNumber ORDER BY COUNT(l) DESC")
    List<Object[]> findTopBorrowingMembers(Pageable pageable);

    @Query("SELECT FUNCTION('MONTH', l.borrowedDate), COUNT(l) FROM Loan l " +
           "WHERE (:startDate IS NULL OR l.borrowedDate >= :startDate) AND " +
           "(:endDate IS NULL OR l.borrowedDate <= :endDate) " +
           "GROUP BY FUNCTION('MONTH', l.borrowedDate) ORDER BY FUNCTION('MONTH', l.borrowedDate)")
    List<Object[]> countMonthlyBorrowings(@Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate);

    @Query("SELECT FUNCTION('MONTH', l.returnedDate), COUNT(l) FROM Loan l " +
           "WHERE l.status = 'RETURNED' AND l.returnedDate IS NOT NULL AND " +
           "(:startDate IS NULL OR l.returnedDate >= :startDate) AND " +
           "(:endDate IS NULL OR l.returnedDate <= :endDate) " +
           "GROUP BY FUNCTION('MONTH', l.returnedDate) ORDER BY FUNCTION('MONTH', l.returnedDate)")
    List<Object[]> countMonthlyReturns(@Param("startDate") LocalDate startDate,
                                       @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(l.fineAmount), 0) FROM Loan l WHERE l.status = 'RETURNED' AND l.fineAmount > 0")
    BigDecimal sumCollectedFines();

    @Query("SELECT COALESCE(SUM(l.fineAmount), 0) FROM Loan l WHERE l.status IN ('BORROWED', 'OVERDUE')")
    BigDecimal sumOutstandingFines();

    @Query("SELECT l FROM Loan l WHERE " +
           "(:startDate IS NULL OR l.borrowedDate >= :startDate) AND " +
           "(:endDate IS NULL OR l.borrowedDate <= :endDate) AND " +
           "(:categoryId IS NULL OR l.book.category.id = :categoryId) AND " +
           "(:memberStatus IS NULL OR l.member.status = :memberStatus)")
    List<Loan> findLoansForReport(@Param("startDate") LocalDate startDate,
                                  @Param("endDate") LocalDate endDate,
                                  @Param("categoryId") Long categoryId,
                                  @Param("memberStatus") com.chamikara.librarymanagement.enums.MemberStatus memberStatus);
}
