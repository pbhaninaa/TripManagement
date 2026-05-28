package com.TripsManagement.TripsManagement.modules.route;


import com.TripsManagement.TripsManagement.modules.tenant.TenantContextManager;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RouteService {

    private final RouteRepository routeRepository;
    private final TenantRepository tenantRepository;

    /**
     * Get all routes for current tenant
     */
    public List<Route> getAllRoutes() {
        UUID tenantId = TenantContextManager.getTenantId();
        return routeRepository.findByTenantId(tenantId);
    }

    /**
     * Get all active routes for current tenant
     */
    public List<Route> getActiveRoutes() {
        UUID tenantId = TenantContextManager.getTenantId();
        return routeRepository.findByTenantIdAndActiveTrue(tenantId);
    }

    /**
     * Get route by ID
     */
    public Route getRouteById(UUID id) {
        UUID tenantId = TenantContextManager.getTenantId();
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Route not found"));

        if (!route.getTenant().getId().equals(tenantId)) {
            throw new RuntimeException("Access denied");
        }

        return route;
    }

    /**
     * Create new route
     */
    @Transactional
    public Route createRoute(Route route) {
        UUID tenantId = TenantContextManager.getTenantId();
        TenantEntity tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        route.setTenant(tenant);
        return routeRepository.save(route);
    }

    /**
     * Update existing route
     */
    @Transactional
    public Route updateRoute(UUID id, Route routeDetails) {
        Route route = getRouteById(id);

        route.setRouteName(routeDetails.getRouteName());
        route.setPickupLocation(routeDetails.getPickupLocation());
        route.setDropoffLocation(routeDetails.getDropoffLocation());
        route.setPricePerLift(routeDetails.getPricePerLift());
        route.setMorningPickupTime(routeDetails.getMorningPickupTime());
        route.setAfternoonPickupTime(routeDetails.getAfternoonPickupTime());
        route.setActiveDays(routeDetails.getActiveDays());
        route.setActive(routeDetails.getActive());

        return routeRepository.save(route);
    }

    /**
     * Delete route
     */
    @Transactional
    public void deleteRoute(UUID id) {
        Route route = getRouteById(id);
        routeRepository.delete(route);
    }

    /**
     * Toggle route active status
     */
    @Transactional
    public Route toggleRouteStatus(UUID id) {
        Route route = getRouteById(id);
        route.setActive(!route.getActive());
        return routeRepository.save(route);
    }
}
