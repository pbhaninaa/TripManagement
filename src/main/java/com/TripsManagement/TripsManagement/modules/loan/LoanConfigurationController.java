package com.TripsManagement.TripsManagement.modules.loan;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loan-configuration")
@RequiredArgsConstructor
public class LoanConfigurationController {

    private final LoanConfigurationService loanConfigurationService;

    /**
     * Get current tenant's loan configuration
     */
    @GetMapping
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<LoanConfiguration> getLoanConfiguration() {
        LoanConfiguration config = loanConfigurationService.getTenantLoanConfiguration();
        if (config == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(config);
    }

    /**
     * Create or update loan configuration (Tenant only)
     */
    @PostMapping
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<LoanConfiguration> saveOrUpdateConfiguration(
            @RequestBody LoanConfigurationDto dto) {
        LoanConfiguration saved = loanConfigurationService.saveOrUpdateConfiguration(dto);
        return ResponseEntity.ok(saved);
    }

    /**
     * Check if loans are enabled
     */
    @GetMapping("/enabled")
    @PreAuthorize("hasAnyRole('TENANT', 'CLIENT')")
    public ResponseEntity<Boolean> areLoansEnabled() {
        return ResponseEntity.ok(loanConfigurationService.areLoansEnabled());
    }
}
