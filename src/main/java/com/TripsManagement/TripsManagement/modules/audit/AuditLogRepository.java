package com.TripsManagement.TripsManagement.modules.audit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
    Page<AuditLog> findAllByTenantId(UUID tenantId, Pageable pageable);
    Page<AuditLog> findByTenantIdAndUserId(UUID tenantId, UUID userId, Pageable pageable);
    Page<AuditLog> findByTenantIdAndEntityType(UUID tenantId, String entityType, Pageable pageable);
}
