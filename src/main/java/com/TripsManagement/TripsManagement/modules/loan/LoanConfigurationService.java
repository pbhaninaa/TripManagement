package com.TripsManagement.TripsManagement.modules.loan;

import com.TripsManagement.TripsManagement.modules.tenant.TenantContextManager;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LoanConfigurationService {

    private final LoanConfigurationRepository loanConfigurationRepository;
    private final TenantRepository tenantRepository;

    /**
     * Get loan configuration for the current tenant
     */
    @Transactional(readOnly = true)
    public LoanConfiguration getTenantLoanConfiguration() {
        UUID tenantId = TenantContextManager.getTenantId();
        return loanConfigurationRepository.findByTenantId(tenantId)
                .orElse(null);
    }

    /**
     * Create or update loan configuration for tenant
     */
    @Transactional
    public LoanConfiguration saveOrUpdateConfiguration(LoanConfigurationDto dto) {
        UUID tenantId = TenantContextManager.getTenantId();

        LoanConfiguration config = loanConfigurationRepository.findByTenantId(tenantId)
                .orElseGet(() -> {
                    LoanConfiguration newConfig = new LoanConfiguration();
                    TenantEntity tenant = tenantRepository.findById(tenantId)
                            .orElseThrow(() -> new RuntimeException("Tenant not found"));
                    newConfig.setTenant(tenant);
                    return newConfig;
                });

        config.setInterestPercentage(dto.getInterestPercentage());
        config.setMaxLoanTermMonths(dto.getMaxLoanTermMonths());
        config.setClientLoanLimit(dto.getClientLoanLimit());
        config.setMinimumLoanAmount(dto.getMinimumLoanAmount());
        config.setLoanEnabled(dto.getLoanEnabled() != null ? dto.getLoanEnabled() : true);

        return loanConfigurationRepository.save(config);
    }

    /**
     * Calculate monthly loan installment based on tenant configuration
     */
    public BigDecimal calculateMonthlyInstallment(BigDecimal loanAmount, Integer months) {
        UUID tenantId = TenantContextManager.getTenantId();
        LoanConfiguration config = loanConfigurationRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new RuntimeException("Loan configuration not found. Please configure loan settings first."));

        if (months > config.getMaxLoanTermMonths()) {
            throw new RuntimeException("Loan term exceeds maximum allowed months: " + config.getMaxLoanTermMonths());
        }

        if (loanAmount.compareTo(config.getClientLoanLimit()) > 0) {
            throw new RuntimeException("Loan amount exceeds client limit: " + config.getClientLoanLimit());
        }

        if (config.getMinimumLoanAmount() != null && loanAmount.compareTo(config.getMinimumLoanAmount()) < 0) {
            throw new RuntimeException("Loan amount below minimum: " + config.getMinimumLoanAmount());
        }

        // Calculate total amount with interest
        BigDecimal monthlyInterestRate = config.getInterestPercentage()
                .divide(BigDecimal.valueOf(100), 6, BigDecimal.ROUND_HALF_UP)
                .divide(BigDecimal.valueOf(12), 6, BigDecimal.ROUND_HALF_UP);

        BigDecimal totalAmount = loanAmount.multiply(
                BigDecimal.ONE.add(
                        monthlyInterestRate.multiply(BigDecimal.valueOf(months))
                )
        );

        // Calculate monthly installment
        return totalAmount.divide(BigDecimal.valueOf(months), 2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Check if loans are enabled for current tenant
     */
    public boolean areLoansEnabled() {
        UUID tenantId = TenantContextManager.getTenantId();
        return loanConfigurationRepository.findByTenantId(tenantId)
                .map(LoanConfiguration::getLoanEnabled)
                .orElse(false);
    }
}
