package com.college.loans.dto.response;

import com.college.loans.entity.NotificationType;
import java.time.LocalDate;

public record DueLoanResponse(Long loanId, NotificationType type, String studentName, String email,
                              String itemName, String barcode, LocalDate returnDate) {
}
