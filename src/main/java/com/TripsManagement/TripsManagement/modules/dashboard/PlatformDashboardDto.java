package com.TripsManagement.TripsManagement.modules.dashboard;

import java.math.BigDecimal;
import java.util.Map;

public record PlatformDashboardDto(
        Long totalTenants,
        Long activeTenants,
        Long totalUsers,
        Long totalCustomers,
        Long totalTrips,
        Map<String, Long> tripsByStatus,
        BigDecimal totalLoanAmount
) {}
