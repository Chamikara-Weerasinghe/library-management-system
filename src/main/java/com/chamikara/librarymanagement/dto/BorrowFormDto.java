package com.chamikara.librarymanagement.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class BorrowFormDto {

    @NotNull(message = "Member is required")
    private Long memberId;

    @NotNull(message = "Book is required")
    private Long bookId;

    @NotNull(message = "Borrowed date is required")
    private LocalDate borrowedDate;

    @NotNull(message = "Due date is required")
    private LocalDate dueDate;

    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public LocalDate getBorrowedDate() {
        return borrowedDate;
    }

    public void setBorrowedDate(LocalDate borrowedDate) {
        this.borrowedDate = borrowedDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @AssertTrue(message = "Due date cannot be earlier than borrowed date")
    public boolean isDueDateValid() {
        if (borrowedDate == null || dueDate == null) {
            return true;
        }
        return !dueDate.isBefore(borrowedDate);
    }
}
