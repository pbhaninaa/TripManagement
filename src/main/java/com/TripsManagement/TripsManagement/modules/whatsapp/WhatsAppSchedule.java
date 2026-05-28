package com.TripsManagement.TripsManagement.modules.whatsapp;

import com.TripsManagement.TripsManagement.common.BaseEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalTime;

/**
 * Configures WhatsApp notification schedules per tenant
 */
@Entity
@Table(name = "whatsapp_schedules")
@Data
@EqualsAndHashCode(callSuper = false)
public class WhatsAppSchedule extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false, unique = true)
    private TenantEntity tenant;

    /**
     * Time for morning lift confirmation message
     */
    @Column(nullable = false)
    private LocalTime morningMessageTime = LocalTime.of(6, 30);

    /**
     * Time for afternoon pickup reminder
     */
    @Column(nullable = false)
    private LocalTime afternoonMessageTime = LocalTime.of(16, 30);

    /**
     * Days when messages should be sent (e.g., "MON,TUE,WED,THU,FRI")
     */
    @Column(nullable = false)
    private String activeDays = "MON,TUE,WED,THU,FRI";

    /**
     * Enable/disable WhatsApp notifications
     */
    @Column(nullable = false)
    private Boolean enabled = true;

    /**
     * Tenant's Twilio WhatsApp number
     */
    @Column(length = 20)
    private String whatsappNumber;
}
