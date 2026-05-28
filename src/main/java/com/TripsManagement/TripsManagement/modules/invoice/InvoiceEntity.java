package com.TripsManagement.TripsManagement.modules.invoice;

import com.TripsManagement.TripsManagement.common.BaseEntity;
import com.TripsManagement.TripsManagement.modules.client.ClientEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "invoices")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceEntity extends BaseEntity {


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private TenantEntity tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private ClientEntity client;

    @Column(name = "invoice_number", nullable = false, unique = true)
    private String invoiceNumber;

    @Column(name = "invoice_month")
    private String invoiceMonth; // Format: "2026-05"

    @Column(name = "trips_total", precision = 10, scale = 2)
    private BigDecimal tripsTotal = BigDecimal.ZERO;

    @Column(name = "num_trips")
    private Integer numTrips = 0;

    @Column(name = "loan_installment", precision = 10, scale = 2)
    private BigDecimal loanInstallment = BigDecimal.ZERO;

    @Column(name = "gross_amount", precision = 10, scale = 2)
    private BigDecimal grossAmount = BigDecimal.ZERO;

    @Column(name = "paid_amount", precision = 10, scale = 2)
    private BigDecimal paidAmount = BigDecimal.ZERO;

    @Column(name = "outstanding_balance", precision = 10, scale = 2)
    private BigDecimal outstandingBalance = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InvoiceStatus status = InvoiceStatus.UNPAID;

    @Column(name = "issued_date", nullable = false)
    private LocalDateTime issuedDate = LocalDateTime.now();

    @Column(name = "due_date")
    private LocalDateTime dueDate;

    @Column(name = "paid_date")
    private LocalDateTime paidDate;

    @Column(name = "sent_date")
    private LocalDateTime sentDate;


    public enum InvoiceStatus {
        DRAFT,
        ISSUED,
        SENT,
        UNPAID,
        PARTIALLY_PAID,
        PAID,
        CANCELLED
    }
}
