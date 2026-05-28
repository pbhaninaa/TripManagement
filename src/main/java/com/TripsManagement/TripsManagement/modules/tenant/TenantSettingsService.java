package com.TripsManagement.TripsManagement.modules.tenant;

import com.TripsManagement.TripsManagement.common.exceptions.ResourceNotFoundException;
import com.TripsManagement.TripsManagement.modules.client.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantSettingsService {

    private final TenantRepository tenantRepository;
    private final TenantSettingsRepository tenantSettingsRepository;

    /**
     * Get settings for tenant (or create defaults if none exist)
     */
    public TenantSettings getSettings(UUID tenantId) {

        TenantEntity tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        return tenantSettingsRepository.findByTenantId(tenantId)
                .orElseGet(() -> createDefaultSettings(tenant));
    }

    /**
     * Update tenant settings
     */
    @Transactional
    public TenantSettings updateSettings(UUID tenantId, TenantSettings updates) {

        TenantEntity tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        TenantSettings settings = getSettings(tenantId);

        if (updates.getOffersLifts() != null) {
            settings.setOffersLifts(updates.getOffersLifts());
        }

        if (updates.getOffersLoans() != null) {
            settings.setOffersLoans(updates.getOffersLoans());
        }

        if (updates.getMorningPickupTime() != null) {
            settings.setMorningPickupTime(updates.getMorningPickupTime());
        }

        if (updates.getEveningPickupTime() != null) {
            settings.setEveningPickupTime(updates.getEveningPickupTime());
        }

        if (updates.getDefaultInterestRate() != null) {
            validateInterestRate(updates.getDefaultInterestRate());
            settings.setDefaultInterestRate(updates.getDefaultInterestRate());
        }

        if (updates.getMinLoanAmount() != null) {
            settings.setMinLoanAmount(updates.getMinLoanAmount());
        }

        if (updates.getMaxLoanAmount() != null) {
            validateLoanAmounts(settings.getMinLoanAmount(), updates.getMaxLoanAmount());
            settings.setMaxLoanAmount(updates.getMaxLoanAmount());
        }

        if (updates.getInvoiceDayOfMonth() != null) {
            validateInvoiceDay(updates.getInvoiceDayOfMonth());
            settings.setInvoiceDayOfMonth(updates.getInvoiceDayOfMonth());
        }

        if (updates.getWhatsappBotPhone() != null) {
            settings.setWhatsappBotPhone(updates.getWhatsappBotPhone());
        }

        return tenantSettingsRepository.save(settings);
    }

    @Transactional
    public TenantSettings enableLifts(UUID tenantId) {
        TenantSettings settings = getSettings(tenantId);
        settings.setOffersLifts(true);
        return tenantSettingsRepository.save(settings);
    }

    @Transactional
    public TenantSettings disableLifts(UUID tenantId) {
        TenantSettings settings = getSettings(tenantId);
        settings.setOffersLifts(false);
        return tenantSettingsRepository.save(settings);
    }

    @Transactional
    public TenantSettings enableLoans(UUID tenantId, BigDecimal interestRate) {

        validateInterestRate(interestRate);

        TenantSettings settings = getSettings(tenantId);
        settings.setOffersLoans(true);
        settings.setDefaultInterestRate(interestRate);

        return tenantSettingsRepository.save(settings);
    }

    @Transactional
    public TenantSettings disableLoans(UUID tenantId) {
        TenantSettings settings = getSettings(tenantId);
        settings.setOffersLoans(false);
        return tenantSettingsRepository.save(settings);
    }

    @Transactional
    public TenantSettings setInvoiceDay(UUID tenantId, Integer day) {

        validateInvoiceDay(day);

        TenantSettings settings = getSettings(tenantId);
        settings.setInvoiceDayOfMonth(day);

        return tenantSettingsRepository.save(settings);
    }

    @Transactional
    public TenantSettings setWhatsAppBotPhone(UUID tenantId, String phoneNumber) {

        validatePhoneNumber(phoneNumber);

        TenantSettings settings = getSettings(tenantId);
        settings.setWhatsappBotPhone(phoneNumber);

        return tenantSettingsRepository.save(settings);
    }

    @Transactional
    public TenantSettings setLoanAmountLimits(UUID tenantId, BigDecimal minAmount, BigDecimal maxAmount) {

        validateLoanAmounts(minAmount, maxAmount);

        TenantSettings settings = getSettings(tenantId);
        settings.setMinLoanAmount(minAmount);
        settings.setMaxLoanAmount(maxAmount);

        return tenantSettingsRepository.save(settings);
    }

    // ================= INTERNAL =================

    private TenantSettings createDefaultSettings(TenantEntity tenant) {

        TenantSettings settings = TenantSettings.builder()
                .tenant(tenant)
                .offersLifts(false)
                .offersLoans(false)
                .morningPickupTime("05:00")
                .eveningPickupTime("16:30")
                .defaultInterestRate(new BigDecimal("5.00"))
                .minLoanAmount(new BigDecimal("1000"))
                .maxLoanAmount(new BigDecimal("50000"))
                .invoiceDayOfMonth(1)
                .whatsappBotPhone("")
                .isActive(true)
                .build();

        return tenantSettingsRepository.save(settings);
    }

    private void validateInterestRate(BigDecimal rate) {
        if (rate == null || rate.compareTo(BigDecimal.ZERO) < 0
                || rate.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new BusinessException("Interest rate must be between 0 and 100");
        }
    }

    private void validateLoanAmounts(BigDecimal min, BigDecimal max) {
        if (min == null || max == null || min.compareTo(BigDecimal.ZERO) <= 0 || max.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Loan amounts must be greater than 0");
        }
        if (min.compareTo(max) >= 0) {
            throw new BusinessException("Minimum loan must be less than maximum loan");
        }
    }

    private void validateInvoiceDay(Integer day) {
        if (day == null || day < 1 || day > 28) {
            throw new BusinessException("Invoice day must be between 1 and 28");
        }
    }

    private void validatePhoneNumber(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new BusinessException("Phone number cannot be empty");
        }

        if (!phone.matches("^\\+?[0-9]{10,15}$")) {
            throw new BusinessException("Invalid phone number format");
        }
    }

    public void setMorningPickupTime(UUID tenantId, String morningTime) {
        TenantSettings settings = getSettings(tenantId);
        settings.setMorningPickupTime(morningTime);
        tenantSettingsRepository.save(settings);
    }

    public TenantSettings setEveningPickupTime(UUID tenantId, String eveningTime) {
        TenantSettings settings = getSettings(tenantId);
        settings.setEveningPickupTime(eveningTime);
        return tenantSettingsRepository.save(settings);
    }
}