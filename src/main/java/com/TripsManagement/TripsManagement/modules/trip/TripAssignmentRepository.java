package com.TripsManagement.TripsManagement.modules.trip;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TripAssignmentRepository extends JpaRepository<TripAssignment, Long> {
    List<TripAssignment> findAllByTenantIdAndTripId(Long tenantId, Long tripId);
    Optional<TripAssignment> findByTenantIdAndTripIdAndUserId(Long tenantId, Long tripId, Long userId);
}
