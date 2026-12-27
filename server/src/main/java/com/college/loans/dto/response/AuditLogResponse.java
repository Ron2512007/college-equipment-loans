package com.college.loans.dto.response;

import com.college.loans.entity.AuditLog;
import java.time.LocalDateTime;

public record AuditLogResponse(Long id, String tableName, Long recordId, String action, String details,
                               String performedBy, LocalDateTime loggedAt) {

    public static AuditLogResponse from(AuditLog entry) {
        return new AuditLogResponse(entry.getId(), entry.getTableName(), entry.getRecordId(), entry.getAction(),
                entry.getDetails(), entry.getPerformedBy(), entry.getLoggedAt());
    }
}
