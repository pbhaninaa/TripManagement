package com.TripsManagement.TripsManagement.modules.route;

import com.TripsManagement.TripsManagement.common.BaseEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalTime;

/**
 * Route represents a daily lift route offered by the tenant.
 * Not a future trip booking, but a recurring daily lift option.
 */
@Entity
@Table(name = "routes")
@Data
@EqualsAndHashCode(callSuper = false)
public class Route extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private TenantEntity tenant;

    @Column(nullable = false)
    private String routeName;

    @Column(nullable = false)
    private String pickupLocation;

    @Column(nullable = false)
    private String dropoffLocation;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal pricePerLift;

    /**
     * Time for morning pickup (to work)
     */
    @Column(nullable = false)
    private LocalTime morningPickupTime;

    /**
     * Time for afternoon pickup (from work)
     */
    @Column(nullable = false)
    private LocalTime afternoonPickupTime;

    /**
     * Days when this route is active (e.g., "MON,TUE,WED,THU,FRI")
     */
    @Column(nullable = false)
    private String activeDays;

    /**
     * Whether this route is currently active
     */
    @Column(nullable = false)
    private Boolean active = true;

    /**
     * Optional description/notes
     */
    @Column(length = 500)
    private String notes;
}
