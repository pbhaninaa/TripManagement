package com.TripsManagement.TripsManagement.modules.trip;

import com.TripsManagement.TripsManagement.common.BaseEntity;
import com.TripsManagement.TripsManagement.common.enums.TripStatusEnum;
import com.TripsManagement.TripsManagement.modules.customer.CustomerEntity;
import com.TripsManagement.TripsManagement.modules.user.UserEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "trips", indexes = {
    @Index(name = "idx_trip_tenant_status", columnList = "tenant_id, status"),
    @Index(name = "idx_trip_customer", columnList = "customer_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerEntity customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private UserEntity createdBy;

    @Column(nullable = false, length = 200)
    private String destination;

    @Column(nullable = false, name = "departure_date")
    private LocalDate departureDate;

    @Column(nullable = false, name = "return_date")
    private LocalDate returnDate;

    @Column(nullable = false, precision = 18, scale = 2, name = "loan_amount")
    private BigDecimal loanAmount;

    @Column(nullable = false, precision = 5, scale = 2, name = "interest_rate")
    private BigDecimal interestRate;

    @Column(nullable = false, precision = 18, scale = 2, name = "total_amount")
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private TripStatusEnum status = TripStatusEnum.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by_user_id")
    private UserEntity approvedBy;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "tenant_id")
    private Long tenantId;
}
