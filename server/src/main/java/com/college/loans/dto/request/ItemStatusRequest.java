package com.college.loans.dto.request;

import com.college.loans.entity.ItemStatus;
import jakarta.validation.constraints.NotNull;

public record ItemStatusRequest(@NotNull(message = "חובה לבחור סטטוס") ItemStatus status) {
}
