package com.college.loans.service;

import com.college.loans.dto.request.RegisterRequest;
import com.college.loans.dto.response.StudentResponse;
import com.college.loans.dto.response.UserResponse;
import com.college.loans.entity.Role;
import com.college.loans.entity.Student;
import com.college.loans.entity.User;
import com.college.loans.exception.ConflictException;
import com.college.loans.exception.NotFoundException;
import com.college.loans.repository.StudentRepository;
import com.college.loans.repository.UserRepository;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    /** Always creates a STUDENT. The request has no role field, so nobody can register as a manager. */
    public UserResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("כבר יש חשבון עם הדוא\"ל הזה");
        }
        if (studentRepository.existsByNationalId(request.nationalId())) {
            throw new ConflictException("כבר יש חשבון עם תעודת הזהות הזו");
        }
        User user = userRepository.save(new User(
                email, passwordEncoder.encode(request.password()), request.fullName().trim(), Role.STUDENT));
        Student student = studentRepository.save(new Student(user, request.nationalId()));
        auditService.record("students", student.getId(), "INSERT", "email=" + email);
        return new UserResponse(user.getId(), user.getEmail(), user.getFullName(), user.getRole());
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> getAll() {
        return studentRepository.findAllWithUser().stream().map(StudentResponse::from).toList();
    }

    /** U5: block or release a student by hand. */
    public StudentResponse setBlocked(Long id, boolean blocked) {
        Student student = studentRepository.findById(id).orElseThrow(() -> new NotFoundException("הסטודנט לא נמצא"));
        student.setBlocked(blocked);
        auditService.record("students", id, "UPDATE", "blocked=" + blocked);
        return StudentResponse.from(student);
    }
}
