package com.TripsManagement.TripsManagement.modules.loan;

import com.TripsManagement.TripsManagement.common.exceptions.ResourceNotFoundException;
import com.TripsManagement.TripsManagement.modules.client.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @PostMapping
    public ResponseEntity<LoanEntity> requestLoan(
            @RequestParam UUID clientId,
            @RequestBody LoanRequestDto request) {
        try {
            LoanEntity loan = loanService.processLoanRequest(null, request.getAmount());
            return ResponseEntity.status(HttpStatus.CREATED).body(loan);
        } catch (BusinessException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{loanId}")
    public ResponseEntity<LoanEntity> getLoan(@PathVariable UUID loanId) {
        try {
            LoanEntity loan = loanService.getLoanById(loanId);
            return ResponseEntity.ok(loan);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{loanId}/approve")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<LoanEntity> approveLoan(
            @PathVariable UUID loanId,
            @RequestParam UUID approverUserId) {
        try {
            LoanEntity loan = loanService.approveLoan(loanId, approverUserId);
            return ResponseEntity.ok(loan);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{loanId}/reject")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<LoanEntity> rejectLoan(
            @PathVariable UUID loanId,
            @RequestParam String reason) {
        try {
            LoanEntity loan = loanService.rejectLoan(loanId, reason);
            return ResponseEntity.ok(loan);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{loanId}/payment")
    public ResponseEntity<?> recordPayment(
            @PathVariable UUID loanId,
            @RequestParam BigDecimal amount) {
        try {
            loanService.recordLoanPayment(loanId, amount);
            return ResponseEntity.ok().body("{\"message\": \"Payment recorded\"}");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<LoanEntity>> getClientLoans(@PathVariable UUID clientId) {
        List<LoanEntity> loans = loanService.getClientLoans(clientId);
        return ResponseEntity.ok(loans);
    }

    @Data
    @AllArgsConstructor
    public static class LoanRequestDto {
        private BigDecimal amount;
    }
}
