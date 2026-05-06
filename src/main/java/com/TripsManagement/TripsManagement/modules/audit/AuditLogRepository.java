package com.TripsManagement.TripsManagement.modules.audit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    Page<AuditLog> findAllByTenantId(Long tenantId, Pageable pageable);
    Page<AuditLog> findByTenantIdAndUserId(Long tenantId, Long userId, Pageable pageable);
    Page<AuditLog> findByTenantIdAndEntityType(Long tenantId, String entityType, Pageable pageable);
}
