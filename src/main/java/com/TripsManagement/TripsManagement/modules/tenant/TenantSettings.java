package com.TripsManagement.TripsManagement.modules.tenant;

import com.TripsManagement.TripsManagement.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "tenant_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TenantSettings extends BaseEntity {


    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private TenantEntity tenant;

    // Lift Configuration
    @Column(nullable = false)
    private Boolean offersLifts = false;

    @Column(name = "morning_pickup_time")
    private String morningPickupTime = "05:00"; // 5:00 AM

    @Column(name = "evening_pickup_time")
    private String eveningPickupTime = "16:30"; // 4:30 PM

    // Loan Configuration
    @Column(nullable = false)
    private Boolean offersLoans = false;

    @Column(name = "default_interest_rate", precision = 5, scale = 2)
    private BigDecimal defaultInterestRate = BigDecimal.ZERO;

    @Column(name = "min_loan_amount", precision = 10, scale = 2)
    private BigDecimal minLoanAmount = new BigDecimal("100");

    @Column(name = "max_loan_amount", precision = 10, scale = 2)
    private BigDecimal maxLoanAmount = new BigDecimal("10000");

    // Invoice Settings
    @Column(name = "invoice_day_of_month")
    private Integer invoiceDayOfMonth = 1; // Day of month to send invoices

    @Column(name = "whatsapp_bot_phone")
    private String whatsappBotPhone; // WhatsApp number for sending messages

    @Column(nullable = false)
    private Boolean isActive = true;
}
