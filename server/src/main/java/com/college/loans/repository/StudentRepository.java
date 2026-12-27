package com.college.loans.repository;

import com.college.loans.entity.Student;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByUserId(Long userId);

    boolean existsByNationalId(String nationalId);

    @Query("select s from Student s join fetch s.user u order by u.fullName")
    List<Student> findAllWithUser();

    /** Locks the student's row, so two bookings of one student are checked one after the other. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Student s where s.user.id = :userId")
    Optional<Student> lockByUserId(Long userId);
}
