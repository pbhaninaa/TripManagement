package com.TripsManagement.TripsManagement.modules.dashboard;

import java.math.BigDecimal;
import java.util.UUID;

public record CustomerDashboardDto(
        UUID customerId,
        String customerName,
        String email,
        String phoneNumber,
        Long totalTrips,
        Long pendingTrips,
        Long approvedTrips,
        Long completedTrips,
        BigDecimal totalLoanAmount,
        BigDecimal activeLoanAmount
) {}
