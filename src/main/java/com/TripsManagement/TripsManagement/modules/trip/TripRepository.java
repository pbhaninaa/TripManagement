package com.TripsManagement.TripsManagement.modules.trip;

import com.TripsManagement.TripsManagement.common.enums.TripStatusEnum;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TripRepository extends JpaRepository<TripEntity, Long> {
    Page<TripEntity> findAllByTenantId(Long tenantId, Pageable pageable);
    Optional<TripEntity> findByIdAndTenantId(Long id, Long tenantId);
    List<TripEntity> findByTenantIdAndStatus(Long tenantId, TripStatusEnum status);
}
