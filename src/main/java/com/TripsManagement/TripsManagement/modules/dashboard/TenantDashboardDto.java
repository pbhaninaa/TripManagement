package com.TripsManagement.TripsManagement.modules.dashboard;

import java.math.BigDecimal;
import java.util.Map;

public record TenantDashboardDto(
        Long totalUsers,
        Long totalCustomers,
        Long activeCustomers,
        Long totalTrips,
        Map<String, Long> tripsByStatus,
        BigDecimal totalLoanAmount,
        BigDecimal pendingLoanAmount
) {}
