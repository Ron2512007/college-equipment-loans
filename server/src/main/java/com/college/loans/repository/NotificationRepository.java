package com.college.loans.repository;

import com.college.loans.entity.Notification;
import com.college.loans.entity.NotificationType;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByLoanStudentUserIdOrderByCreatedAtDescIdDesc(Long userId);

    boolean existsByLoanIdAndTypeAndCreatedAtGreaterThanEqual(Long loanId, NotificationType type, LocalDateTime from);
}
