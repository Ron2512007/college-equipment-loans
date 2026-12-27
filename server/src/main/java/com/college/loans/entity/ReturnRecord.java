package com.college.loans.entity;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** S2.2: how the item came back. loan_id is both the primary key and the foreign key, so a loan has one return at most. */
@Entity
@Table(name = "returns",
        check = @CheckConstraint(name = "chk_description_required",
                constraint = "item_condition = 'OK' OR description IS NOT NULL"))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReturnRecord {

    @Id
    private Long loanId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "loan_id")
    private Loan loan;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "item_condition", nullable = false)
    private ItemCondition condition;

    @Size(max = 500)
    @Column(length = 500)
    private String description;

    @Size(max = 300)
    @Column(length = 300)
    private String photoUrl;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recorded_by", nullable = false)
    private User recordedBy;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime recordedAt;

    public ReturnRecord(Loan loan, ItemCondition condition, String description, String photoUrl,
                        User recordedBy, LocalDateTime recordedAt) {
        this.loan = loan;
        this.condition = condition;
        this.description = description;
        this.photoUrl = photoUrl;
        this.recordedBy = recordedBy;
        this.recordedAt = recordedAt;
    }
}
