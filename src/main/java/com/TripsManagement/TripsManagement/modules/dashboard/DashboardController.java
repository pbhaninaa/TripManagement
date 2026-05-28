package com.TripsManagement.TripsManagement.modules.dashboard;

import com.TripsManagement.TripsManagement.common.ApiResponse;
import com.TripsManagement.TripsManagement.security.SecurityUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Dashboard analytics endpoints")
@SecurityRequirement(name = "bearerAuth")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/platform-admin")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    @Operation(summary = "Get platform-wide dashboard (Platform Admin only)")
    public ResponseEntity<ApiResponse<PlatformDashboardDto>> getPlatformDashboard() {
        PlatformDashboardDto dashboard = dashboardService.getPlatformDashboard();
        return ResponseEntity.ok(ApiResponse.success(dashboard, "Platform dashboard retrieved successfully"));
    }

    @GetMapping("/tenant")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'TENANT_MANAGER')")
    @Operation(summary = "Get tenant dashboard")
    public ResponseEntity<ApiResponse<TenantDashboardDto>> getTenantDashboard(
            @AuthenticationPrincipal SecurityUserPrincipal principal
    ) {
        TenantDashboardDto dashboard = dashboardService.getTenantDashboard(principal.getTenantId());
        return ResponseEntity.ok(ApiResponse.success(dashboard, "Tenant dashboard retrieved successfully"));
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'TENANT_MANAGER', 'TENANT_AGENT', 'CLIENT')")
    @Operation(summary = "Get customer dashboard")
    public ResponseEntity<ApiResponse<CustomerDashboardDto>> getCustomerDashboard(
            @PathVariable UUID customerId,
            @AuthenticationPrincipal SecurityUserPrincipal principal
    ) {
        CustomerDashboardDto dashboard = dashboardService.getCustomerDashboard(
                customerId,
                principal.getTenantId()
        );
        return ResponseEntity.ok(ApiResponse.success(dashboard, "Customer dashboard retrieved successfully"));
    }
}
