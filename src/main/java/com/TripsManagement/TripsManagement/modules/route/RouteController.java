package com.TripsManagement.TripsManagement.modules.route;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/routes")
@RequiredArgsConstructor
public class RouteController {

    private final RouteService routeService;

    /**
     * Get all routes for current tenant
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'TENANT_MANAGER')")
    public ResponseEntity<List<Route>> getAllRoutes() {
        return ResponseEntity.ok(routeService.getAllRoutes());
    }

    /**
     * Get all active routes
     */
    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'TENANT_MANAGER')")
    public ResponseEntity<List<Route>> getActiveRoutes() {
        return ResponseEntity.ok(routeService.getActiveRoutes());
    }

    /**
     * Get route by ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'TENANT_MANAGER')")
    public ResponseEntity<Route> getRouteById(@PathVariable UUID id) {
        return ResponseEntity.ok(routeService.getRouteById(id));
    }

    /**
     * Create new route
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'TENANT_MANAGER')")
    public ResponseEntity<Route> createRoute(@RequestBody Route route) {
        Route created = routeService.createRoute(route);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Update existing route
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'TENANT_MANAGER')")
    public ResponseEntity<Route> updateRoute(@PathVariable UUID id, @RequestBody Route route) {
        Route updated = routeService.updateRoute(id, route);
        return ResponseEntity.ok(updated);
    }

    /**
     * Delete route
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<Void> deleteRoute(@PathVariable UUID id) {
        routeService.deleteRoute(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Toggle route active status
     */
    @PatchMapping("/{id}/toggle-status")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'TENANT_MANAGER')")
    public ResponseEntity<Route> toggleRouteStatus(@PathVariable UUID id) {
        Route updated = routeService.toggleRouteStatus(id);
        return ResponseEntity.ok(updated);
    }
}
