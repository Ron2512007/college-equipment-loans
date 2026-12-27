package com.college.loans.dto.request;

import jakarta.validation.constraints.NotBlank;

public record PickupRequest(
        @NotBlank(message = "חובה לסרוק ברקוד") String barcode,
        @NotBlank(message = "חובה להזין תעודת זהות") String nationalId) {
}
