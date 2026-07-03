package com.chamikara.librarymanagement.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ReturnFormDto {

    @NotNull(message = "Loan is required")
    private Long loanId;

    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;

    public Long getLoanId() {
        return loanId;
    }

    public void setLoanId(Long loanId) {
        this.loanId = loanId;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
