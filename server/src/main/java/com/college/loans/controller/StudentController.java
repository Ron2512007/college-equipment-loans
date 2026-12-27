package com.college.loans.controller;

import com.college.loans.dto.request.BlockRequest;
import com.college.loans.dto.response.StudentResponse;
import com.college.loans.service.StudentService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping
    public List<StudentResponse> getAll() {
        return studentService.getAll();
    }

    @PatchMapping("/{id}/blocked")
    public StudentResponse setBlocked(@PathVariable Long id, @Valid @RequestBody BlockRequest request) {
        return studentService.setBlocked(id, request.blocked());
    }
}
