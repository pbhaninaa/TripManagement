package com.TripsManagement.TripsManagement.modules.whatsapp;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WhatsAppInteractionRepository extends JpaRepository<WhatsAppInteractionEntity, UUID> {

    List<WhatsAppInteractionEntity> findByClientIdAndInteractionType(UUID clientId,
            WhatsAppInteractionEntity.InteractionType type);

    @Query("SELECT i FROM WhatsAppInteractionEntity i WHERE i.client.id = :clientId AND i.status = 'PENDING' ORDER BY i.messageDate DESC")
    List<WhatsAppInteractionEntity> findPendingInteractionsForClient(@Param("clientId") UUID clientId);

    @Query("SELECT i FROM WhatsAppInteractionEntity i WHERE i.tenant.id = :tenantId AND i.interactionType = :type AND i.status = 'PENDING'")
    List<WhatsAppInteractionEntity> findPendingInteractionsForTenantByType(@Param("tenantId") UUID tenantId,
            @Param("type") WhatsAppInteractionEntity.InteractionType type);

    boolean existsByTenantIdAndProviderMessageId(UUID tenantId, String providerMessageId);

    Optional<WhatsAppInteractionEntity> findTopByClientIdAndStatusOrderByMessageDateDesc(
            UUID clientId,
            WhatsAppInteractionEntity.InteractionStatus status
    );
}
