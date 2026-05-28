package com.TripsManagement.TripsManagement.modules.loan;

import com.TripsManagement.TripsManagement.modules.client.BusinessException;
import com.TripsManagement.TripsManagement.modules.client.ClientEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantSettings;
import com.TripsManagement.TripsManagement.modules.tenant.TenantSettingsService;
import com.TripsManagement.TripsManagement.modules.whatsapp.WhatsAppInteractionRepository;
import com.TripsManagement.TripsManagement.common.exceptions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LoanService {

        private final LoanRepository loanRepository;
        private final WhatsAppInteractionRepository whatsAppInteractionRepository;
        private final TenantSettingsService tenantSettingsService;

        /**
         * Process loan request from client via WhatsApp
         * Validates credit limit and creates loan entity
         */
        @Transactional
        public LoanEntity processLoanRequest(ClientEntity client, BigDecimal requestedAmount)
                        throws BusinessException {

                TenantEntity tenant = client.getTenant();
                TenantSettings settings = tenantSettingsService.getSettings(tenant.getId());

                if (!settings.getOffersLoans()) {
                        throw new BusinessException("Tenant does not offer loan services");
                }

                // Validate requested amount within limits
                if (requestedAmount.compareTo(settings.getMinLoanAmount()) < 0) {
                        throw new BusinessException("Requested amount below minimum: " + settings.getMinLoanAmount());
                }

                if (requestedAmount.compareTo(settings.getMaxLoanAmount()) > 0) {
                        throw new BusinessException("Requested amount exceeds maximum: " + settings.getMaxLoanAmount());
                }

                // Check client credit limit
                validateClientCreditLimit(client, requestedAmount);

                // Check monthly loan limit
                BigDecimal currentMonthlyLoans = getCurrentMonthlyLoanAmount(client);
                BigDecimal availableMonthly = settings.getMaxLoanAmount().subtract(currentMonthlyLoans);

                if (requestedAmount.compareTo(availableMonthly) > 0) {
                        throw new BusinessException(
                                        "Requested amount exceeds monthly limit. Available: " + availableMonthly);
                }

                // Calculate interest and total
                BigDecimal principalAmount = requestedAmount;
                BigDecimal interestRate = settings.getDefaultInterestRate();
                BigDecimal interestAmount = calculateInterest(principalAmount, interestRate);
                BigDecimal totalAmount = principalAmount.add(interestAmount);

                // Calculate monthly installment (12 months default)
                int numInstallments = 12;
                BigDecimal monthlyInstallment = totalAmount.divide(
                                BigDecimal.valueOf(numInstallments),
                                2,
                                RoundingMode.HALF_UP);

                // Create loan entity
                LoanEntity loan = LoanEntity.builder()
                                .tenant(tenant)
                                .client(client)
                                .principalAmount(principalAmount)
                                .interestRate(interestRate)
                                .totalAmount(totalAmount)
                                .monthlyInstallment(monthlyInstallment)
                                .numInstallments(numInstallments)
                                .paidInstallments(0)
                                .outstandingBalance(totalAmount)
                                .status(LoanEntity.LoanStatus.PENDING)
                                .createdAt(LocalDateTime.now())
                                .build();

                return loanRepository.save(loan);
        }

        /**
         * Approve pending loan
         */
        @Transactional
        public LoanEntity approveLoan(UUID loanId, UUID approverUserId) throws ResourceNotFoundException {
                LoanEntity loan = loanRepository.findById(loanId)
                                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));

                if (loan.getStatus() != LoanEntity.LoanStatus.PENDING) {
                        throw new BusinessException("Loan is not in PENDING status");
                }

                loan.setStatus(LoanEntity.LoanStatus.APPROVED);
                loan.setApprovalDate(LocalDateTime.now());
                loan.setDisbursementDate(LocalDateTime.now());
                loan.setStatus(LoanEntity.LoanStatus.ACTIVE);

                return loanRepository.save(loan);
        }

        /**
         * Reject pending loan
         */
        @Transactional
        public LoanEntity rejectLoan(UUID loanId, String reason) throws ResourceNotFoundException {
                LoanEntity loan = loanRepository.findById(loanId)
                                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));

                if (loan.getStatus() != LoanEntity.LoanStatus.PENDING) {
                        throw new BusinessException("Loan is not in PENDING status");
                }

                loan.setStatus(LoanEntity.LoanStatus.REJECTED);
                loan.setNote(reason);

                return loanRepository.save(loan);
        }

        /**
         * Record loan payment
         */
        @Transactional
        public void recordLoanPayment(UUID loanId, BigDecimal paymentAmount) throws ResourceNotFoundException {
                LoanEntity loan = loanRepository.findById(loanId)
                                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));

                if (loan.getStatus() != LoanEntity.LoanStatus.ACTIVE) {
                        throw new BusinessException("Loan is not active");
                }

                // Update outstanding balance
                BigDecimal newBalance = loan.getOutstandingBalance().subtract(paymentAmount);
                loan.setOutstandingBalance(newBalance);

                // Check if fully paid
                if (newBalance.compareTo(BigDecimal.ZERO) <= 0) {
                        loan.setStatus(LoanEntity.LoanStatus.PAID_OFF);
                        loan.setDisbursementDate(LocalDateTime.now());
                } else {
                        // Update paid installments count
                        int paidInstallments = (int) (loan.getTotalAmount().subtract(newBalance)
                                        .divide(loan.getMonthlyInstallment(), RoundingMode.HALF_UP).longValue());
                        loan.setPaidInstallments(Math.min(paidInstallments, loan.getNumInstallments()));
                }

                loanRepository.save(loan);
        }

        /**
         * Validate client has not exceeded credit limit
         */
        private void validateClientCreditLimit(ClientEntity client, BigDecimal requestedAmount)
                        throws BusinessException {

                BigDecimal availableCredit = client.getLoanLimit().subtract(client.getCurrentLoanBalance());

                if (requestedAmount.compareTo(availableCredit) > 0) {
                        throw new BusinessException("Insufficient credit limit. Available: " + availableCredit);
                }
        }

        /**
         * Get total loans for current month
         */
        private BigDecimal getCurrentMonthlyLoanAmount(ClientEntity client) {
                List<LoanEntity> currentMonthLoans = loanRepository.findByClientIdAndStatus(
                                client.getId(),
                                "ACTIVE");

                // Filter for current month only
                LocalDateTime monthStart = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0)
                                .withSecond(0);

                return currentMonthLoans.stream()
                                .filter(l -> l.getCreatedAt().isAfter(monthStart))
                                .map(LoanEntity::getPrincipalAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        /**
         * Calculate interest amount
         */
        private BigDecimal calculateInterest(BigDecimal principal, BigDecimal interestRate) {
                return principal.multiply(interestRate)
                                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }

        public LoanEntity getLoanById(UUID loanId) {
                return loanRepository.findById(loanId).orElseThrow(() -> new ResourceNotFoundException("Loan not found"));
        }

        public List<LoanEntity> getClientLoans(UUID clientId) {
                return loanRepository.findByClientId(clientId);
        }
}