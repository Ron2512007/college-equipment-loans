package com.college.loans.dto.request;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/** There is no student id here on purpose: the student is always the one who is logged in. */
public record NewLoanRequest(
        @NotNull(message = "חובה לבחור פריט") Long itemId,
        @NotNull(message = "חובה לבחור תאריך איסוף") LocalDate pickupDate,
        @NotNull(message = "חובה לבחור תאריך החזרה") LocalDate returnDate) {
}
