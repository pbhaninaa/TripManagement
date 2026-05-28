package com.TripsManagement.TripsManagement.modules.lift;

import com.TripsManagement.TripsManagement.modules.client.ClientEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantContextManager;
import com.TripsManagement.TripsManagement.modules.client.ClientRepository;
import com.TripsManagement.TripsManagement.modules.route.Route;
import com.TripsManagement.TripsManagement.modules.route.RouteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DailyLiftConfirmationService {

    private final DailyLiftConfirmationRepository confirmationRepository;
    private final RouteRepository routeRepository;
    private final ClientRepository clientRepository;

    /**
     * Create or get today's confirmation record for a client and route
     */
    @Transactional
    public DailyLiftConfirmation getOrCreateTodayConfirmation(UUID clientId, UUID routeId) {
        LocalDate today = LocalDate.now();
        return confirmationRepository
                .findByClientIdAndRouteIdAndLiftDate(clientId, routeId, today)
                .orElseGet(() -> {
                    ClientEntity client = clientRepository.findById(clientId)
                            .orElseThrow(() -> new RuntimeException("Client not found"));
                    Route route = routeRepository.findById(routeId)
                            .orElseThrow(() -> new RuntimeException("Route not found"));

                    DailyLiftConfirmation confirmation = new DailyLiftConfirmation();
                    confirmation.setClient(client);
                    confirmation.setRoute(route);
                    confirmation.setLiftDate(today);
                    confirmation.setStatus(LiftConfirmationStatus.PENDING);

                    return confirmationRepository.save(confirmation);
                });
    }

    /**
     * Confirm morning lift
     */
    @Transactional
    public DailyLiftConfirmation confirmMorningLift(UUID clientId, UUID routeId) {
        DailyLiftConfirmation confirmation = getOrCreateTodayConfirmation(clientId, routeId);
        confirmation.setMorningRequested(true);
        confirmation.setMorningConfirmedAt(LocalDateTime.now());
        confirmation.setStatus(LiftConfirmationStatus.CONFIRMED);

        // Calculate charge
        updateAmountCharged(confirmation);

        return confirmationRepository.save(confirmation);
    }

    /**
     * Confirm afternoon lift
     */
    @Transactional
    public DailyLiftConfirmation confirmAfternoonLift(UUID clientId, UUID routeId) {
        DailyLiftConfirmation confirmation = getOrCreateTodayConfirmation(clientId, routeId);
        confirmation.setAfternoonRequested(true);
        confirmation.setAfternoonConfirmedAt(LocalDateTime.now());
        confirmation.setStatus(LiftConfirmationStatus.CONFIRMED);

        // Calculate charge
        updateAmountCharged(confirmation);

        return confirmationRepository.save(confirmation);
    }

    /**
     * Cancel morning lift
     */
    @Transactional
    public DailyLiftConfirmation cancelMorningLift(UUID clientId, UUID routeId, String reason) {
        DailyLiftConfirmation confirmation = getOrCreateTodayConfirmation(clientId, routeId);
        confirmation.setMorningRequested(false);
        confirmation.setMorningCancelledAt(LocalDateTime.now());
        confirmation.setNotes(reason);

        if (!confirmation.getAfternoonRequested()) {
            confirmation.setStatus(LiftConfirmationStatus.CANCELLED);
            confirmation.setAmountCharged(BigDecimal.ZERO);
        } else {
            updateAmountCharged(confirmation);
        }

        return confirmationRepository.save(confirmation);
    }

    /**
     * Cancel afternoon lift
     */
    @Transactional
    public DailyLiftConfirmation cancelAfternoonLift(UUID clientId, UUID routeId, String reason) {
        DailyLiftConfirmation confirmation = getOrCreateTodayConfirmation(clientId, routeId);
        confirmation.setAfternoonRequested(false);
        confirmation.setAfternoonCancelledAt(LocalDateTime.now());
        confirmation.setNotes(reason);

        if (!confirmation.getMorningRequested()) {
            confirmation.setStatus(LiftConfirmationStatus.CANCELLED);
            confirmation.setAmountCharged(BigDecimal.ZERO);
        } else {
            updateAmountCharged(confirmation);
        }

        return confirmationRepository.save(confirmation);
    }

    /**
     * Mark lift as completed
     */
    @Transactional
    public DailyLiftConfirmation completeLift(UUID confirmationId) {
        DailyLiftConfirmation confirmation = confirmationRepository.findById(confirmationId)
                .orElseThrow(() -> new RuntimeException("Confirmation not found"));

        confirmation.setStatus(LiftConfirmationStatus.COMPLETED);
        return confirmationRepository.save(confirmation);
    }

    /**
     * Mark lift as no-show
     */
    @Transactional
    public DailyLiftConfirmation markNoShow(UUID confirmationId) {
        DailyLiftConfirmation confirmation = confirmationRepository.findById(confirmationId)
                .orElseThrow(() -> new RuntimeException("Confirmation not found"));

        confirmation.setStatus(LiftConfirmationStatus.NO_SHOW);
        return confirmationRepository.save(confirmation);
    }

    /**
     * Get all confirmations for a date
     */
    public List<DailyLiftConfirmation> getConfirmationsByDate(LocalDate date) {
        UUID tenantId = TenantContextManager.getTenantId();
        return confirmationRepository.findByTenantIdAndDateRange(tenantId, date, date);
    }

    /**
     * Get confirmations for a client in a date range
     */
    public List<DailyLiftConfirmation> getClientConfirmations(UUID clientId, LocalDate startDate, LocalDate endDate) {
        return confirmationRepository.findByClientIdAndLiftDateBetween(clientId, startDate, endDate);
    }

    /**
     * Get confirmations for current tenant in a date range
     */
    public List<DailyLiftConfirmation> getTenantConfirmations(LocalDate startDate, LocalDate endDate) {
        UUID tenantId = TenantContextManager.getTenantId();
        return confirmationRepository.findByTenantIdAndDateRange(tenantId, startDate, endDate);
    }

    /**
     * Calculate total lifts for a client in a month
     */
    public Long countCompletedLifts(UUID clientId, LocalDate startDate, LocalDate endDate) {
        return confirmationRepository.countCompletedLiftsByClientAndDateRange(clientId, startDate, endDate);
    }

    /**
     * Helper method to update amount charged based on confirmed lifts
     */
    private void updateAmountCharged(DailyLiftConfirmation confirmation) {
        Route route = confirmation.getRoute();
        BigDecimal pricePerLift = route.getPricePerLift();

        int liftsCount = 0;
        if (confirmation.getMorningRequested()) liftsCount++;
        if (confirmation.getAfternoonRequested()) liftsCount++;

        BigDecimal totalCharge = pricePerLift.multiply(BigDecimal.valueOf(liftsCount));
        confirmation.setAmountCharged(totalCharge);
    }
}
