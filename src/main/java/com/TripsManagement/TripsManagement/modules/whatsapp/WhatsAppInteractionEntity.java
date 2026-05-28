package com.TripsManagement.TripsManagement.modules.whatsapp;

import com.TripsManagement.TripsManagement.common.BaseEntity;
import com.TripsManagement.TripsManagement.modules.client.ClientEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "whatsapp_interactions",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_whatsapp_interaction_tenant_provider_message",
                        columnNames = {"tenant_id", "provider_message_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WhatsAppInteractionEntity extends BaseEntity {


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private TenantEntity tenant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private ClientEntity client;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InteractionType interactionType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MessageDirection messageDirection;

    @Column(nullable = false)
    private String message;

    @Column(name = "response_message")
    private String responseMessage;

    @Column(name = "provider_message_id", length = 100)
    private String providerMessageId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InteractionStatus status;

    @Column(name = "message_date", nullable = false)
    private LocalDateTime messageDate = LocalDateTime.now();

    @Column(name = "response_date")
    private LocalDateTime responseDate;

    public enum InteractionType {
        LIFT_CONFIRMATION, // Daily lift availability questions
        LOAN_REQUEST, // Client requesting a loan
        LOAN_APPROVAL, // Tenant approving/rejecting loan
        PAYMENT_REMINDER, // Invoice/payment reminder
        INVOICE_DELIVERY // Monthly invoice
    }

    public enum MessageDirection {
        OUTBOUND, // System to Client
        INBOUND // Client to System
    }

    public enum InteractionStatus {
        PENDING, // Waiting for response
        RESPONDED, // Client responded
        PROCESSED, // Response processed by system
        FAILED // Failed to send/process
    }
}
