package com.TripsManagement.TripsManagement.modules.tenant;

import com.TripsManagement.TripsManagement.common.ApiResponse;
import com.TripsManagement.TripsManagement.security.SecurityUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/tenants")
@RequiredArgsConstructor
@Tag(name = "Tenants", description = "Tenant management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class TenantController {

    private final TenantService tenantService;

    @GetMapping
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    @Operation(summary = "Get all tenants (Platform Admin only)")
    public ResponseEntity<ApiResponse<List<TenantResponseDto>>> getAllTenants() {
        List<TenantEntity> tenants = tenantService.getAllTenants();
        List<TenantResponseDto> response = tenants.stream()
                .map(t -> new TenantResponseDto(
                        t.getId(),
                        t.getName(),
                        t.getCode(),
                        t.getIsActive(),
                        t.getContactEmail(),
                        t.getContactPhone(),
                        t.getCreatedAt(),
                        t.getUpdatedAt()
                ))
                .toList();
        return ResponseEntity.ok(ApiResponse.success(response, "Tenants retrieved successfully"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('PLATFORM_ADMIN') or (hasRole('TENANT_ADMIN') and @tenantSecurityService.isSameTenant(#id, authentication.principal.tenantId))")
    @Operation(summary = "Get tenant by ID")
    public ResponseEntity<ApiResponse<TenantResponseDto>> getTenantById(@PathVariable UUID id) {
        TenantEntity tenant = tenantService.getTenantById(id);
        TenantResponseDto response = new TenantResponseDto(
                tenant.getId(),
                tenant.getName(),
                tenant.getCode(),
                tenant.getIsActive(),
                tenant.getContactEmail(),
                tenant.getContactPhone(),
                tenant.getCreatedAt(),
                tenant.getUpdatedAt()
        );
        return ResponseEntity.ok(ApiResponse.success(response, "Tenant retrieved successfully"));
    }

    @PostMapping
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    @Operation(summary = "Create a new tenant (Platform Admin only)")
    public ResponseEntity<ApiResponse<TenantResponseDto>> createTenant(
            @Valid @RequestBody CreateTenantRequest request,
            @AuthenticationPrincipal SecurityUserPrincipal principal
    ) {
        TenantResponseDto tenant = tenantService.createTenant(request, principal.getId());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(tenant, "Tenant created successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PLATFORM_ADMIN') or (hasRole('TENANT_ADMIN') and @tenantSecurityService.isSameTenant(#id, authentication.principal.tenantId))")
    @Operation(summary = "Update tenant")
    public ResponseEntity<ApiResponse<TenantResponseDto>> updateTenant(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTenantRequest request
    ) {
        TenantResponseDto tenant = tenantService.updateTenant(id, request);
        return ResponseEntity.ok(ApiResponse.success(tenant, "Tenant updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    @Operation(summary = "Delete (deactivate) tenant (Platform Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteTenant(@PathVariable UUID id) {
        tenantService.deleteTenant(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Tenant deactivated successfully"));
    }
}
