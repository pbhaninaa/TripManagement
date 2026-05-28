package com.TripsManagement.TripsManagement.modules.loan;

import com.TripsManagement.TripsManagement.common.BaseEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Loan configuration set by tenant to define loan terms and limits.
 * This includes interest percentage, maximum loan term, and client loan limits.
 */
@Entity
@Table(name = "loan_configurations")
@Data
public class LoanConfiguration extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false, unique = true)
    private TenantEntity tenant;

    /**
     * Annual interest rate percentage (e.g., 15.5 for 15.5%)
     */
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal interestPercentage;

    /**
     * Maximum loan term in months
     */
    @Column(nullable = false)
    private Integer maxLoanTermMonths;

    /**
     * Maximum loan amount a client can request
     */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal clientLoanLimit;

    /**
     * Minimum loan amount allowed
     */
    @Column(precision = 15, scale = 2)
    private BigDecimal minimumLoanAmount;

    /**
     * Whether loan feature is enabled for this tenant
     */
    @Column(nullable = false)
    private Boolean loanEnabled = true;
}
