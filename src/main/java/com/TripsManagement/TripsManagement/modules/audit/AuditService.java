package com.TripsManagement.TripsManagement.modules.audit;

import com.TripsManagement.TripsManagement.modules.tenant.TenantContextManager;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantRepository;
import com.TripsManagement.TripsManagement.modules.user.UserEntity;
import com.TripsManagement.TripsManagement.modules.user.UserRepositoryInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepositoryInterface userRepository;
    private final TenantRepository tenantRepository;

    @Transactional
    public void logAction(UUID userId, String action, String entityType, String details) {
        UserEntity user = userId != null ? userRepository.findById(userId).orElse(null) : null;
        UUID tenantId = TenantContextManager.getTenantId();
        TenantEntity tenant = tenantId != null ? tenantRepository.findById(tenantId).orElse(null) : null;

        AuditLog log = AuditLog.builder()
                .user(user)
                .tenant(tenant)
                .action(action)
                .entityType(entityType)
                .details(details)
                .timestamp(LocalDateTime.now())
                .build();

        auditLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> getAuditLogs(Pageable pageable) {
        UUID tenantId = TenantContextManager.getTenantId();
        return auditLogRepository.findAllByTenantId(tenantId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> getAuditLogsByUser(UUID userId, Pageable pageable) {
        UUID tenantId = TenantContextManager.getTenantId();
        return auditLogRepository.findByTenantIdAndUserId(tenantId, userId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> getAuditLogsByEntityType(String entityType, Pageable pageable) {
        UUID tenantId = TenantContextManager.getTenantId();
        return auditLogRepository.findByTenantIdAndEntityType(tenantId, entityType, pageable);
    }
}
