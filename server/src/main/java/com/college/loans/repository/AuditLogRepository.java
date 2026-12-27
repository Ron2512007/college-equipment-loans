package com.college.loans.repository;

import com.college.loans.entity.AuditLog;
import java.util.List;
import org.springframework.data.repository.Repository;

/** Extends Repository and not JpaRepository on purpose: this way there is no delete method at all. */
public interface AuditLogRepository extends Repository<AuditLog, Long> {

    AuditLog save(AuditLog entry);

    List<AuditLog> findTop200ByOrderByIdDesc();
}
