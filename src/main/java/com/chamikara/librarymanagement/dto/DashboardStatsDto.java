package com.chamikara.librarymanagement.dto;

public class DashboardStatsDto {

    private long totalBooks;
    private long totalCopies;
    private long availableCopies;
    private long totalMembers;
    private long activeMembers;
    private long borrowedBooks;
    private long overdueBooks;
    private long returnedToday;
    private java.math.BigDecimal collectedFines = java.math.BigDecimal.ZERO;

    public long getTotalBooks() {
        return totalBooks;
    }

    public void setTotalBooks(long totalBooks) {
        this.totalBooks = totalBooks;
    }

    public long getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(long totalCopies) {
        this.totalCopies = totalCopies;
    }

    public long getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(long availableCopies) {
        this.availableCopies = availableCopies;
    }

    public long getTotalMembers() {
        return totalMembers;
    }

    public void setTotalMembers(long totalMembers) {
        this.totalMembers = totalMembers;
    }

    public long getActiveMembers() {
        return activeMembers;
    }

    public void setActiveMembers(long activeMembers) {
        this.activeMembers = activeMembers;
    }

    public long getBorrowedBooks() {
        return borrowedBooks;
    }

    public void setBorrowedBooks(long borrowedBooks) {
        this.borrowedBooks = borrowedBooks;
    }

    public long getOverdueBooks() {
        return overdueBooks;
    }

    public void setOverdueBooks(long overdueBooks) {
        this.overdueBooks = overdueBooks;
    }

    public long getReturnedToday() {
        return returnedToday;
    }

    public void setReturnedToday(long returnedToday) {
        this.returnedToday = returnedToday;
    }

    public java.math.BigDecimal getCollectedFines() {
        return collectedFines;
    }

    public void setCollectedFines(java.math.BigDecimal collectedFines) {
        this.collectedFines = collectedFines;
    }
}
