package com.TripsManagement.TripsManagement.modules.client;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClientRepository extends JpaRepository<ClientEntity, UUID> {

    Optional<ClientEntity> findByPhoneNumberAndTenantId(String phoneNumber, UUID tenantId);

    boolean existsByPhoneNumberAndTenantId(String phoneNumber, UUID tenantId);

    List<ClientEntity> findByTenantId(UUID tenantId);

    List<ClientEntity> findByTenantIdAndAvailableForLiftsAndIsActive(UUID tenantId, boolean availableForLifts,
            boolean isActive);

    @Query("SELECT c FROM ClientEntity c WHERE c.tenant.id = :tenantId AND c.isActive = true")
    List<ClientEntity> findActiveClientsByTenant(@Param("tenantId") UUID tenantId);

    List<ClientEntity> findByTenant_IdAndIsActiveTrue(UUID id);

    ClientEntity findByPhoneNumber(String phoneNumber);
}