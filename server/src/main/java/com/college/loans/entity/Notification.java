package com.college.loans.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** A message to the student who owns the loan (U3, S1.3, S2.3). */
@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "loan_id", nullable = false)
    private Loan loan;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "notify_type", nullable = false)
    private NotificationType type;

    @NotBlank
    @Size(max = 800)
    @Column(nullable = false, length = 800)
    private String message;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime createdAt;

    public Notification(Loan loan, NotificationType type, String message, LocalDateTime createdAt) {
        this.loan = loan;
        this.type = type;
        this.message = message;
        this.createdAt = createdAt;
    }
}
