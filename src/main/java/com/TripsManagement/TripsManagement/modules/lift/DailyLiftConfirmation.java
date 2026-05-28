package com.TripsManagement.TripsManagement.modules.lift;

import com.TripsManagement.TripsManagement.common.BaseEntity;
import com.TripsManagement.TripsManagement.modules.client.ClientEntity;
import com.TripsManagement.TripsManagement.modules.route.Route;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Tracks daily lift confirmations from clients.
 * Each day, clients confirm if they need a lift.
 */
@Entity
@Table(name = "daily_lift_confirmations")
@Data
@EqualsAndHashCode(callSuper = false)
public class DailyLiftConfirmation extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private ClientEntity client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    @Column(nullable = false)
    private LocalDate liftDate;

    /**
     * Morning lift (to work)
     */
    @Column(nullable = false)
    private Boolean morningRequested = false;

    private LocalDateTime morningConfirmedAt;

    private LocalDateTime morningCancelledAt;

    /**
     * Afternoon lift (from work)
     */
    @Column(nullable = false)
    private Boolean afternoonRequested = false;

    private LocalDateTime afternoonConfirmedAt;

    private LocalDateTime afternoonCancelledAt;

    /**
     * Amount charged for this lift
     */
    @Column(precision = 15, scale = 2)
    private BigDecimal amountCharged;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LiftConfirmationStatus status = LiftConfirmationStatus.PENDING;

    /**
     * Notes (e.g., cancellation reason)
     */
    @Column(length = 500)
    private String notes;
}
