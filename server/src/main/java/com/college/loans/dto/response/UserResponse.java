package com.college.loans.dto.response;

import com.college.loans.entity.Role;

/** Never includes the password hash. */
public record UserResponse(Long id, String email, String fullName, Role role) {
}
