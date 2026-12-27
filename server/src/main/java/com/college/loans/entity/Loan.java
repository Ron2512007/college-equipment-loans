package com.college.loans.entity;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

/**
 * A booking that becomes a loan when the item is handed over.
 * The rules are checked in LoanService. The two simple check constraints are only a safety net.
 */
@Entity
@Table(name = "loans",
        indexes = {
            @Index(name = "idx_loans_item_dates", columnList = "item_id, pickup_date, return_date"),
            @Index(name = "idx_loans_student_status", columnList = "student_id, status")
        },
        check = {
            @CheckConstraint(name = "chk_loan_dates", constraint = "return_date >= pickup_date"),
            @CheckConstraint(name = "chk_max_7_days", constraint = "return_date <= pickup_date + INTERVAL '7' DAY")
        })
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @NotNull
    @Column(nullable = false)
    private LocalDate pickupDate;

    @NotNull
    @Column(nullable = false)
    private LocalDate returnDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LoanStatus status = LoanStatus.AWAITING_PICKUP;

    /** S2.1: when the item was handed over, and which manager did it. */
    private LocalDateTime pickedUpAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "picked_up_by")
    private User pickedUpBy;

    private LocalDateTime returnedAt;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Two managers who update the same loan together: the second one gets 409 instead of overwriting. */
    @Version
    private long version;

    public Loan(Student student, Item item, LocalDate pickupDate, LocalDate returnDate) {
        this.student = student;
        this.item = item;
        this.pickupDate = pickupDate;
        this.returnDate = returnDate;
    }

    public boolean isOverdue(LocalDate today) {
        return status == LoanStatus.ON_LOAN && returnDate.isBefore(today);
    }
}
