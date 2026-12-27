package com.college.loans.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ItemRequest(
        @NotBlank(message = "חובה למלא ברקוד") @Size(max = 30, message = "ברקוד יכול להכיל עד 30 תווים") String barcode,
        @NotBlank(message = "חובה למלא שם פריט") @Size(max = 100, message = "שם הפריט ארוך מדי") String name,
        @NotNull(message = "חובה לבחור קטגוריה") Long categoryId) {
}
