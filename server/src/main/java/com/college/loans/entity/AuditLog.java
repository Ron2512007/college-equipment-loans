package com.college.loans.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * N3: a log that is only added to. There are no setters and Hibernate treats the rows as read-only.
 * There is no foreign key on purpose, so the history does not depend on the rows it describes.
 */
@Entity
@Immutable
@Table(name = "audit_log")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String tableName;

    @Column(nullable = false)
    private Long recordId;

    @Column(nullable = false, length = 30)
    private String action;

    @Column(length = 1000)
    private String details;

    @Column(nullable = false, length = 120)
    private String performedBy;

    @Column(nullable = false)
    private LocalDateTime loggedAt;

    public AuditLog(String tableName, Long recordId, String action, String details,
                    String performedBy, LocalDateTime loggedAt) {
        this.tableName = tableName;
        this.recordId = recordId;
        this.action = action;
        this.details = details;
        this.performedBy = performedBy;
        this.loggedAt = loggedAt;
    }
}
