package com.TripsManagement.TripsManagement.modules.audit;

import com.TripsManagement.TripsManagement.modules.tenant.TenantContextManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Transactional
    public void logAction(Long userId, String action, String entityType, String details) {
        AuditLog log = AuditLog.builder()
                .userId(userId)
                .action(action)
                .entityType(entityType)
                .details(details)
                .timestamp(LocalDateTime.now())
                .tenantId(TenantContextManager.getTenantId())
                .build();
        
        auditLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> getAuditLogs(Pageable pageable) {
        Long tenantId = TenantContextManager.getTenantId();
        return auditLogRepository.findAllByTenantId(tenantId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> getAuditLogsByUser(Long userId, Pageable pageable) {
        Long tenantId = TenantContextManager.getTenantId();
        return auditLogRepository.findByTenantIdAndUserId(tenantId, userId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> getAuditLogsByEntityType(String entityType, Pageable pageable) {
        Long tenantId = TenantContextManager.getTenantId();
        return auditLogRepository.findByTenantIdAndEntityType(tenantId, entityType, pageable);
    }
}
