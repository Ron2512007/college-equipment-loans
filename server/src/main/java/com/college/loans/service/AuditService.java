package com.college.loans.service;

import com.college.loans.dto.response.AuditLogResponse;
import com.college.loans.entity.AuditLog;
import com.college.loans.repository.AuditLogRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** N3: writes down who did what and when. */
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final Clock clock;

    @Transactional
    public void record(String tableName, Long recordId, String action, String details) {
        auditLogRepository.save(
                new AuditLog(tableName, recordId, action, details, currentUser(), LocalDateTime.now(clock)));
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponse> latest() {
        return auditLogRepository.findTop200ByOrderByIdDesc().stream().map(AuditLogResponse::from).toList();
    }

    /** The nightly jobs run without a logged-in user. */
    private String currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication == null ? "system" : authentication.getName();
    }
}
