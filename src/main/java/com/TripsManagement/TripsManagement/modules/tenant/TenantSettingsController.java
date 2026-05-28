package com.TripsManagement.TripsManagement.modules.tenant;

import com.TripsManagement.TripsManagement.common.exceptions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/tenant/settings")
@RequiredArgsConstructor
@PreAuthorize("hasRole('TENANT_ADMIN')")
public class TenantSettingsController {

    private final TenantSettingsService tenantSettingsService;

    @GetMapping("/{tenantId}")
    public ResponseEntity<TenantSettings> getSettings(@PathVariable UUID tenantId) {
        try {
            TenantSettings settings = tenantSettingsService.getSettings(tenantId);
            return ResponseEntity.ok(settings);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{tenantId}")
    public ResponseEntity<TenantSettings> updateSettings(
            @PathVariable UUID tenantId,
            @RequestBody TenantSettings updates) {
        try {
            TenantSettings settings = tenantSettingsService.updateSettings(tenantId, updates);
            return ResponseEntity.ok(settings);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{tenantId}/lifts/enable")
    public ResponseEntity<TenantSettings> enableLifts(@PathVariable UUID tenantId) {
        try {
            TenantSettings settings = tenantSettingsService.enableLifts(tenantId);
            return ResponseEntity.ok(settings);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{tenantId}/lifts/disable")
    public ResponseEntity<TenantSettings> disableLifts(@PathVariable UUID tenantId) {
        try {
            TenantSettings settings = tenantSettingsService.disableLifts(tenantId);
            return ResponseEntity.ok(settings);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{tenantId}/loans/enable")
    public ResponseEntity<TenantSettings> enableLoans(
            @PathVariable UUID tenantId,
            @RequestParam BigDecimal interestRate) {
        try {
            TenantSettings settings = tenantSettingsService.enableLoans(tenantId, interestRate);
            return ResponseEntity.ok(settings);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{tenantId}/loans/disable")
    public ResponseEntity<TenantSettings> disableLoans(@PathVariable UUID tenantId) {
        try {
            TenantSettings settings = tenantSettingsService.disableLoans(tenantId);
            return ResponseEntity.ok(settings);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{tenantId}/pickup-times")
    public ResponseEntity<?> setPickupTimes(
            @PathVariable UUID tenantId,
            @RequestParam String morningTime,
            @RequestParam String eveningTime) {
        try {
            tenantSettingsService.setMorningPickupTime(tenantId, morningTime);
            TenantSettings settings = tenantSettingsService.setEveningPickupTime(tenantId, eveningTime);
            return ResponseEntity.ok(settings);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{tenantId}/invoice-day")
    public ResponseEntity<?> setInvoiceDay(
            @PathVariable UUID tenantId,
            @RequestParam Integer day) {
        try {
            TenantSettings settings = tenantSettingsService.setInvoiceDay(tenantId, day);
            return ResponseEntity.ok(settings);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
