package com.TripsManagement.TripsManagement.modules.lift;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/lift-confirmations")
@RequiredArgsConstructor
public class DailyLiftConfirmationController {

    private final DailyLiftConfirmationService confirmationService;

    /**
     * Confirm morning lift for client
     */
    @PostMapping("/morning/confirm")
    public ResponseEntity<DailyLiftConfirmation> confirmMorningLift(
            @RequestParam UUID clientId,
            @RequestParam UUID routeId) {
        DailyLiftConfirmation confirmation = confirmationService.confirmMorningLift(clientId, routeId);
        return ResponseEntity.ok(confirmation);
    }

    /**
     * Confirm afternoon lift for client
     */
    @PostMapping("/afternoon/confirm")
    public ResponseEntity<DailyLiftConfirmation> confirmAfternoonLift(
            @RequestParam UUID clientId,
            @RequestParam UUID routeId) {
        DailyLiftConfirmation confirmation = confirmationService.confirmAfternoonLift(clientId, routeId);
        return ResponseEntity.ok(confirmation);
    }

    /**
     * Cancel morning lift
     */
    @PostMapping("/morning/cancel")
    public ResponseEntity<DailyLiftConfirmation> cancelMorningLift(
            @RequestParam UUID clientId,
            @RequestParam UUID routeId,
            @RequestParam(required = false) String reason) {
        DailyLiftConfirmation confirmation = confirmationService.cancelMorningLift(clientId, routeId, reason);
        return ResponseEntity.ok(confirmation);
    }

    /**
     * Cancel afternoon lift
     */
    @PostMapping("/afternoon/cancel")
    public ResponseEntity<DailyLiftConfirmation> cancelAfternoonLift(
            @RequestParam UUID clientId,
            @RequestParam UUID routeId,
            @RequestParam(required = false) String reason) {
        DailyLiftConfirmation confirmation = confirmationService.cancelAfternoonLift(clientId, routeId, reason);
        return ResponseEntity.ok(confirmation);
    }

    /**
     * Mark lift as completed (tenant only)
     */
    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'TENANT_MANAGER')")
    public ResponseEntity<DailyLiftConfirmation> completeLift(@PathVariable UUID id) {
        DailyLiftConfirmation confirmation = confirmationService.completeLift(id);
        return ResponseEntity.ok(confirmation);
    }

    /**
     * Mark lift as no-show (tenant only)
     */
    @PatchMapping("/{id}/no-show")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'TENANT_MANAGER')")
    public ResponseEntity<DailyLiftConfirmation> markNoShow(@PathVariable UUID id) {
        DailyLiftConfirmation confirmation = confirmationService.markNoShow(id);
        return ResponseEntity.ok(confirmation);
    }

    /**
     * Get all confirmations for a specific date (tenant only)
     */
    @GetMapping("/date/{date}")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'TENANT_MANAGER')")
    public ResponseEntity<List<DailyLiftConfirmation>> getConfirmationsByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<DailyLiftConfirmation> confirmations = confirmationService.getConfirmationsByDate(date);
        return ResponseEntity.ok(confirmations);
    }

    /**
     * Get confirmations for a client in a date range
     */
    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<DailyLiftConfirmation>> getClientConfirmations(
            @PathVariable UUID clientId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<DailyLiftConfirmation> confirmations =
            confirmationService.getClientConfirmations(clientId, startDate, endDate);
        return ResponseEntity.ok(confirmations);
    }

    /**
     * Get all confirmations for tenant in a date range
     */
    @GetMapping("/tenant")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'TENANT_MANAGER')")
    public ResponseEntity<List<DailyLiftConfirmation>> getTenantConfirmations(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<DailyLiftConfirmation> confirmations =
            confirmationService.getTenantConfirmations(startDate, endDate);
        return ResponseEntity.ok(confirmations);
    }

    /**
     * Count completed lifts for a client
     */
    @GetMapping("/client/{clientId}/count")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'TENANT_MANAGER')")
    public ResponseEntity<Long> countCompletedLifts(
            @PathVariable UUID clientId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Long count = confirmationService.countCompletedLifts(clientId, startDate, endDate);
        return ResponseEntity.ok(count);
    }
}
