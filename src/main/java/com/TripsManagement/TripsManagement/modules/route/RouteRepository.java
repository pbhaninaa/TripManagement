package com.TripsManagement.TripsManagement.modules.route;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RouteRepository extends JpaRepository<Route, UUID> {

    /**
     * Find all routes for a specific tenant
     */
    List<Route> findByTenantId(UUID tenantId);

    /**
     * Find all active routes for a tenant
     */
    List<Route> findByTenantIdAndActiveTrue(UUID tenantId);

    /**
     * Find route by name for a tenant
     */
    Route findByTenantIdAndRouteName(UUID tenantId, String routeName);
}
