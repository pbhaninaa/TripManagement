package com.TripsManagement.TripsManagement.modules.notification;

import com.TripsManagement.TripsManagement.common.enums.NotificationStatusEnum;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationLogRepository extends JpaRepository<NotificationLogEntity, UUID> {
    Page<NotificationLogEntity> findAllByTenantId(UUID tenantId, Pageable pageable);
    Optional<NotificationLogEntity> findByIdAndTenantId(UUID id, UUID tenantId);
    List<NotificationLogEntity> findTop20ByStatusAndRetryCountLessThanOrderByCreatedAtAsc(
        NotificationStatusEnum status,
        int retryCount
    );
}
