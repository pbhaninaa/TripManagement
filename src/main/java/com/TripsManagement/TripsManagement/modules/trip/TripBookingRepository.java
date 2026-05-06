package com.TripsManagement.TripsManagement.modules.trip;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TripBookingRepository extends JpaRepository<TripBooking, Long> {
    List<TripBooking> findByClientId(Long clientId);
}