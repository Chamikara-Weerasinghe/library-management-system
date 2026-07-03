package com.chamikara.librarymanagement.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ReportDataDto {

    private List<CategoryCountDto> booksByCategory = new ArrayList<>();
    private List<BookCountDto> mostBorrowedBooks = new ArrayList<>();
    private List<MemberLoanCountDto> topBorrowingMembers = new ArrayList<>();
    private List<MonthlyCountDto> monthlyBorrowings = new ArrayList<>();
    private List<MonthlyCountDto> monthlyReturns = new ArrayList<>();
    private long overdueLoans;
    private BigDecimal totalCollectedFines = BigDecimal.ZERO;
    private BigDecimal totalOutstandingFines = BigDecimal.ZERO;

    public List<CategoryCountDto> getBooksByCategory() {
        return booksByCategory;
    }

    public void setBooksByCategory(List<CategoryCountDto> booksByCategory) {
        this.booksByCategory = booksByCategory;
    }

    public List<BookCountDto> getMostBorrowedBooks() {
        return mostBorrowedBooks;
    }

    public void setMostBorrowedBooks(List<BookCountDto> mostBorrowedBooks) {
        this.mostBorrowedBooks = mostBorrowedBooks;
    }

    public List<MemberLoanCountDto> getTopBorrowingMembers() {
        return topBorrowingMembers;
    }

    public void setTopBorrowingMembers(List<MemberLoanCountDto> topBorrowingMembers) {
        this.topBorrowingMembers = topBorrowingMembers;
    }

    public List<MonthlyCountDto> getMonthlyBorrowings() {
        return monthlyBorrowings;
    }

    public void setMonthlyBorrowings(List<MonthlyCountDto> monthlyBorrowings) {
        this.monthlyBorrowings = monthlyBorrowings;
    }

    public List<MonthlyCountDto> getMonthlyReturns() {
        return monthlyReturns;
    }

    public void setMonthlyReturns(List<MonthlyCountDto> monthlyReturns) {
        this.monthlyReturns = monthlyReturns;
    }

    public long getOverdueLoans() {
        return overdueLoans;
    }

    public void setOverdueLoans(long overdueLoans) {
        this.overdueLoans = overdueLoans;
    }

    public BigDecimal getTotalCollectedFines() {
        return totalCollectedFines;
    }

    public void setTotalCollectedFines(BigDecimal totalCollectedFines) {
        this.totalCollectedFines = totalCollectedFines;
    }

    public BigDecimal getTotalOutstandingFines() {
        return totalOutstandingFines;
    }

    public void setTotalOutstandingFines(BigDecimal totalOutstandingFines) {
        this.totalOutstandingFines = totalOutstandingFines;
    }

    public static class CategoryCountDto {
        private String categoryName;
        private long count;

        public CategoryCountDto(String categoryName, long count) {
            this.categoryName = categoryName;
            this.count = count;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public long getCount() {
            return count;
        }
    }

    public static class BookCountDto {
        private String bookTitle;
        private long count;

        public BookCountDto(String bookTitle, long count) {
            this.bookTitle = bookTitle;
            this.count = count;
        }

        public String getBookTitle() {
            return bookTitle;
        }

        public long getCount() {
            return count;
        }
    }

    public static class MemberLoanCountDto {
        private String memberName;
        private String membershipNumber;
        private long count;

        public MemberLoanCountDto(String memberName, String membershipNumber, long count) {
            this.memberName = memberName;
            this.membershipNumber = membershipNumber;
            this.count = count;
        }

        public String getMemberName() {
            return memberName;
        }

        public String getMembershipNumber() {
            return membershipNumber;
        }

        public long getCount() {
            return count;
        }
    }

    public static class MonthlyCountDto {
        private int month;
        private long count;

        public MonthlyCountDto(int month, long count) {
            this.month = month;
            this.count = count;
        }

        public int getMonth() {
            return month;
        }

        public long getCount() {
            return count;
        }

        public String getMonthName() {
            return java.time.Month.of(month).name();
        }
    }
}
