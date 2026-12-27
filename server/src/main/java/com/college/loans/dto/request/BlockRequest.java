package com.college.loans.dto.request;

import jakarta.validation.constraints.NotNull;

public record BlockRequest(@NotNull(message = "חובה לציין אם לחסום") Boolean blocked) {
}
