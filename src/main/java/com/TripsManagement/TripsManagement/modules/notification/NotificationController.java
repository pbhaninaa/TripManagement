package com.TripsManagement.TripsManagement.modules.notification;

import com.TripsManagement.TripsManagement.common.ApiResponse;
import com.TripsManagement.TripsManagement.modules.tenant.TenantContextManager;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Notification management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/whatsapp")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','TENANT_ADMIN','TENANT_MANAGER','TENANT_AGENT')")
    @Operation(summary = "Send WhatsApp notification")
    public ResponseEntity<ApiResponse<String>> sendWhatsAppNotification(
            @Valid @RequestBody WhatsAppMessageRequest request
    ) {
        notificationService.sendWhatsAppNotification(TenantContextManager.getTenantId(), request);
        return ResponseEntity.ok(ApiResponse.success("Notification queued for sending", "Notification sent"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get notification log by ID")
    public ResponseEntity<ApiResponse<NotificationLogEntity>> getNotificationById(@PathVariable UUID id) {
        NotificationLogEntity log = notificationService.getNotificationById(id);
        return ResponseEntity.ok(ApiResponse.success(log, "Notification retrieved successfully"));
    }
}
