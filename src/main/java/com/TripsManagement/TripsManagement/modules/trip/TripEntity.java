package com.TripsManagement.TripsManagement.modules.trip;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.TripsManagement.TripsManagement.common.BaseEntity;
import com.TripsManagement.TripsManagement.common.enums.TripStatusEnum;
import com.TripsManagement.TripsManagement.modules.client.ClientEntity;
import com.TripsManagement.TripsManagement.modules.customer.CustomerEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import com.TripsManagement.TripsManagement.modules.user.UserEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "trips", indexes = {
        @Index(name = "idx_trip_customer", columnList = "customer_id"),
        @Index(name = "idx_trip_client", columnList = "client_id"),
        @Index(name = "idx_trip_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private CustomerEntity customer; // For legacy loan-based trips

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private ClientEntity client; // For lift-based trips (WhatsApp)

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private TenantEntity tenant;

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

    // Lift-specific fields
    @Enumerated(EnumType.STRING)
    @Column(name = "trip_period")
    private TripPeriod tripPeriod; // MORNING or EVENING

    @Column(name = "pickup_location")
    private String pickupLocation;

    @Column(name = "dropoff_location")
    private String dropoffLocation;

    @Column(name = "trip_cost", precision = 10, scale = 2)
    private BigDecimal tripCost;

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

    public enum TripPeriod {
        MORNING,
        EVENING
    }
}
