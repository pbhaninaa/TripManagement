package com.TripsManagement.TripsManagement.modules.client;

import com.TripsManagement.TripsManagement.common.BaseEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "clients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ClientEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private TenantEntity tenant;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String phoneNumber; // WhatsApp number for communication

    @Column(nullable = false, unique = true)
    private String email;

    // Loan Configuration
    @Column(name = "loan_limit", precision = 10, scale = 2)
    private BigDecimal loanLimit = BigDecimal.ZERO;

    @Column(name = "current_loan_balance", precision = 10, scale = 2)
    private BigDecimal currentLoanBalance = BigDecimal.ZERO;

    @Column(name = "monthly_loan_limit", precision = 10, scale = 2)
    private BigDecimal monthlyLoanLimit = BigDecimal.ZERO;

    // Lift Configuration
    @Column(name = "available_for_lifts")
    private Boolean availableForLifts = true;

    @Column(name = "preferred_pickup_location")
    private String preferredPickupLocation;

    // Status
    @Column(nullable = false)
    private Boolean isActive = true;


}
