package com.college.loans.dto.request;

import com.college.loans.entity.ItemCondition;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ReturnRequest(
        @NotNull(message = "חובה לבחור את מצב הפריט") ItemCondition condition,
        @Size(max = 500, message = "התיאור יכול להכיל עד 500 תווים") String description,
        @Size(max = 300, message = "הקישור לתמונה ארוך מדי")
        @Pattern(regexp = "(https?://.+)?", message = "קישור לתמונה מתחיל ב-http או https")
        String photoUrl) {
}
