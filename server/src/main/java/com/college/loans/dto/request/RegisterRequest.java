package com.college.loans.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "חובה למלא שם מלא")
        @Size(max = 100, message = "השם ארוך מדי")
        String fullName,

        @NotNull(message = "חובה למלא תעודת זהות")
        @Pattern(regexp = "\\d{9}", message = "תעודת זהות היא 9 ספרות")
        String nationalId,

        @NotNull(message = "חובה למלא דוא\"ל")
        @Size(max = 120, message = "כתובת הדוא\"ל ארוכה מדי")
        @Pattern(regexp = "(?i)[a-z0-9._+-]+@(student\\.)?college\\.ac\\.il",
                message = "אפשר להירשם רק עם דוא\"ל של המכללה (college.ac.il)")
        String email,

        @NotNull(message = "חובה לבחור סיסמה")
        @Size(min = 8, max = 64, message = "הסיסמה צריכה להיות באורך 8 עד 64 תווים")
        String password) {
}
