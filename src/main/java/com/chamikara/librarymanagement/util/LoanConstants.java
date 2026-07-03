package com.chamikara.librarymanagement.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class LoanConstants {

    public static final int MAX_ACTIVE_LOANS = 3;
    public static final int DEFAULT_BORROW_DAYS = 14;
    public static final BigDecimal FINE_PER_DAY = new BigDecimal("50.00");

    private LoanConstants() {
    }

    public static BigDecimal calculateFine(LocalDate dueDate, LocalDate returnDate) {
        LocalDate effectiveReturnDate = returnDate != null ? returnDate : LocalDate.now();
        if (!effectiveReturnDate.isAfter(dueDate)) {
            return BigDecimal.ZERO;
        }
        long overdueDays = ChronoUnit.DAYS.between(dueDate, effectiveReturnDate);
        return FINE_PER_DAY.multiply(BigDecimal.valueOf(overdueDays));
    }

    public static long calculateOverdueDays(LocalDate dueDate, LocalDate returnDate) {
        LocalDate effectiveReturnDate = returnDate != null ? returnDate : LocalDate.now();
        if (!effectiveReturnDate.isAfter(dueDate)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(dueDate, effectiveReturnDate);
    }
}
