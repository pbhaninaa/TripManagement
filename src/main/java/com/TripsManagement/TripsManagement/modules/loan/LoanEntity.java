package com.TripsManagement.TripsManagement.modules.loan;

import com.TripsManagement.TripsManagement.common.BaseEntity;
import com.TripsManagement.TripsManagement.modules.client.ClientEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Access(AccessType.FIELD) // ✅ IMPORTANT FIX: force field-based mapping
public class LoanEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private TenantEntity tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private ClientEntity client;

    @Column(name = "principal_amount", precision = 10, scale = 2, nullable = false)
    private BigDecimal principalAmount;

    @Column(name = "note", nullable = true)
    private String note;

    @Column(name = "interest_rate", precision = 5, scale = 2)
    private BigDecimal interestRate;

    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "monthly_installment", precision = 10, scale = 2)
    private BigDecimal monthlyInstallment;

    @Column(name = "num_installments")
    private Integer numInstallments = 1;

    @Column(name = "paid_installments")
    private Integer paidInstallments = 0;

    @Column(name = "outstanding_balance", precision = 10, scale = 2)
    private BigDecimal outstandingBalance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LoanStatus status = LoanStatus.PENDING;

    @Column(name = "approval_date")
    private LocalDateTime approvalDate;

    @Column(name = "disbursement_date")
    private LocalDateTime disbursementDate;

    @Column(name = "due_date")
    private LocalDateTime dueDate;

    public enum LoanStatus {
        PENDING,
        APPROVED,
        REJECTED,
        ACTIVE,
        PAID_OFF,
        DEFAULTED
    }
}