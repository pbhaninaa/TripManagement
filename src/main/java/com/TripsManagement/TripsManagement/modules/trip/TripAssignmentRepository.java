package com.TripsManagement.TripsManagement.modules.trip;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TripAssignmentRepository extends JpaRepository<TripAssignment, UUID> {
    List<TripAssignment> findAllByTripId(UUID tripId);
    Optional<TripAssignment> findByTripIdAndUserId(UUID tripId, UUID userId);
}
