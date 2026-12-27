package com.college.loans.dto.response;

import com.college.loans.entity.Student;

public record StudentResponse(Long id, String nationalId, String fullName, String email, boolean blocked) {

    public static StudentResponse from(Student student) {
        return new StudentResponse(student.getId(), student.getNationalId(),
                student.getUser().getFullName(), student.getUser().getEmail(), student.isBlocked());
    }
}
