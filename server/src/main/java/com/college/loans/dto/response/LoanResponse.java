package com.college.loans.dto.response;

import com.college.loans.entity.Loan;
import com.college.loans.entity.LoanStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record LoanResponse(
        Long id,
        Long studentId,
        String studentName,
        String nationalId,
        Long itemId,
        String barcode,
        String itemName,
        LocalDate pickupDate,
        LocalDate returnDate,
        LoanStatus status,
        boolean overdue,
        LocalDateTime pickedUpAt,
        String pickedUpBy,
        LocalDateTime returnedAt) {

    public static LoanResponse from(Loan loan, LocalDate today) {
        return new LoanResponse(
                loan.getId(),
                loan.getStudent().getId(),
                loan.getStudent().getUser().getFullName(),
                loan.getStudent().getNationalId(),
                loan.getItem().getId(),
                loan.getItem().getBarcode(),
                loan.getItem().getName(),
                loan.getPickupDate(),
                loan.getReturnDate(),
                loan.getStatus(),
                loan.isOverdue(today),
                loan.getPickedUpAt(),
                loan.getPickedUpBy() == null ? null : loan.getPickedUpBy().getFullName(),
                loan.getReturnedAt());
    }
}
