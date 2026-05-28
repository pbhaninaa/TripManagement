package com.TripsManagement.TripsManagement.modules.trip;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TripBookingRepository extends JpaRepository<TripBooking, UUID> {
    List<TripBooking> findByClientId(UUID clientId);
}