package com.TripsManagement.TripsManagement.modules.user;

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
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "User management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class UserManagementController {

    private final UserService userService;

    @PostMapping
    @PreAuthorize("hasRole('TENANT_ADMIN')or hasRole('PLATFORM_ADMIN')")
    @Operation(summary = "Create a new user (TENANT_ADMIN only - can create users within their tenant)")
    public ResponseEntity<ApiResponse<UserResponseDto>> createUser(
            @Valid @RequestBody CreateUserRequest request,
            @AuthenticationPrincipal SecurityUserPrincipal principal
    ) {
        UserResponseDto user = userService.createUser(request, principal.getTenantId(), principal.getId());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(user, "User created successfully"));
    }

    @GetMapping("/tenant/{tenantId}")
    @PreAuthorize("hasRole('TENANT_ADMIN') or hasRole('PLATFORM_ADMIN')")
    @Operation(summary = "Get all users in a tenant")
    public ResponseEntity<ApiResponse<List<UserResponseDto>>> getUsersByTenant(
            @PathVariable UUID tenantId,
            @AuthenticationPrincipal SecurityUserPrincipal principal
    ) {
        List<UserResponseDto> users = userService.getUsersByTenantId(tenantId, principal);
        return ResponseEntity.ok(ApiResponse.success(users, "Users retrieved successfully"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('TENANT_ADMIN') or hasRole('PLATFORM_ADMIN')")
    @Operation(summary = "Get user by ID")
    public ResponseEntity<ApiResponse<UserResponseDto>> getUserById(
            @PathVariable UUID id,
            @AuthenticationPrincipal SecurityUserPrincipal principal
    ) {
        UserResponseDto user = userService.getUserByIdWithAuthorization(id, principal);
        return ResponseEntity.ok(ApiResponse.success(user, "User retrieved successfully"));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('TENANT_ADMIN') or hasRole('PLATFORM_ADMIN')")
    @Operation(summary = "Activate or deactivate a user")
    public ResponseEntity<ApiResponse<UserResponseDto>> updateUserStatus(
            @PathVariable UUID id,
            @RequestParam Boolean isActive,
            @AuthenticationPrincipal SecurityUserPrincipal principal
    ) {
        UserResponseDto user = userService.updateUserStatus(id, isActive, principal);
        return ResponseEntity.ok(ApiResponse.success(user, "User status updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TENANT_ADMIN') or hasRole('PLATFORM_ADMIN')")
    @Operation(summary = "Deactivate a user (soft delete)")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @PathVariable UUID id,
            @AuthenticationPrincipal SecurityUserPrincipal principal
    ) {
        userService.deleteUser(id, principal);
        return ResponseEntity.ok(ApiResponse.success(null, "User deactivated successfully"));
    }
}
