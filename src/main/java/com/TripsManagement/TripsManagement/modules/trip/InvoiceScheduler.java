package com.TripsManagement.TripsManagement.modules.trip;

import com.TripsManagement.TripsManagement.modules.invoice.InvoiceGenerationService;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantRepository;
import com.TripsManagement.TripsManagement.modules.tenant.TenantSettings;
import com.TripsManagement.TripsManagement.modules.tenant.TenantSettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceScheduler {

    private final InvoiceGenerationService invoiceGenerationService;
    private final TenantSettingsService tenantSettingsService;
    private final TenantRepository tenantRepository;

    @Scheduled(cron = "0 0 1 * * *") // 1st of every month at 01:00
    public void generateAndSendMonthlyInvoices() {

        List<TenantEntity> tenants = tenantRepository.findAll();

        YearMonth targetMonth = YearMonth.now().minusMonths(1);

        LocalDate startDate = targetMonth.atDay(1);
        LocalDate endDate = targetMonth.atEndOfMonth();

        int today = LocalDate.now().getDayOfMonth();

        for (TenantEntity tenant : tenants) {

            TenantSettings settings = tenantSettingsService.getSettings(tenant.getId());

            Integer invoiceDay = settings.getInvoiceDayOfMonth();

            if (invoiceDay != null && invoiceDay == today) {
                invoiceGenerationService.generateInvoicesForTenant(
                        tenant,
                        startDate,
                        endDate,
                        targetMonth
                );
            }
        }
    }
}