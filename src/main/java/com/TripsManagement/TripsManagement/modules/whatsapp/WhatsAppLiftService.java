package com.TripsManagement.TripsManagement.modules.whatsapp;

import com.TripsManagement.TripsManagement.modules.client.ClientEntity;
import com.TripsManagement.TripsManagement.modules.loan.LoanEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantSettings;
import com.TripsManagement.TripsManagement.modules.tenant.TenantSettingsService;
import com.TripsManagement.TripsManagement.modules.trip.TripEntity;
import com.TripsManagement.TripsManagement.modules.notification.NotificationService;
import com.TripsManagement.TripsManagement.modules.notification.WhatsAppMessageRequest;
import com.TripsManagement.TripsManagement.common.exceptions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WhatsAppLiftService {

    private final WhatsAppInteractionRepository whatsAppInteractionRepository;
    private final NotificationService notificationService;
    private final TenantSettingsService tenantSettingsService;

    /**
     * Scheduled task: Send daily lift confirmations at 5:00 AM (morning)
     * Runs Monday - Friday
     */
    @Scheduled(cron = "0 0 5 * * MON-FRI")
    @Transactional
    public void sendMorningLiftConfirmations() {
        List<TenantEntity> activeTenants = getTenantsThatOfferLifts();

        for (TenantEntity tenant : activeTenants) {
            List<ClientEntity> availableClients = getAvailableClientsForTenant(tenant);

            for (ClientEntity client : availableClients) {
                String message = "Good morning! ☀️ Are you available for pickup today at " +
                        getTenantMorningTime(tenant) + "? Reply YES or NO";

                sendLiftConfirmationMessage(tenant, client, message, TripEntity.TripPeriod.MORNING);
            }
        }
    }

    /**
     * Scheduled task: Send lift confirmations at 4:30 PM (evening)
     * Runs Monday - Friday
     */
    @Scheduled(cron = "0 30 16 * * MON-FRI") // 4:30 PM (16:30), Monday to Friday
    @Transactional
    public void sendEveningLiftConfirmations() {
        List<TenantEntity> activeTenants = getTenantsThatOfferLifts();

        for (TenantEntity tenant : activeTenants) {
            List<ClientEntity> availableClients = getAvailableClientsForTenant(tenant);

            for (ClientEntity client : availableClients) {
                String message = "Hello! 🚗 Are you available for pickup tomorrow at " +
                        getTenantMorningTime(tenant) + "? Reply YES or NO";

                sendLiftConfirmationMessage(tenant, client, message, TripEntity.TripPeriod.EVENING);
            }
        }
    }

    /**
     * Process lift confirmation response from client
     */
    @Transactional
    public void processLiftConfirmationResponse(ClientEntity client, String response, TripEntity.TripPeriod period) {
        boolean isConfirmed = response.equalsIgnoreCase("YES") || response.equalsIgnoreCase("Y");

        if (isConfirmed) {
            // Record confirmed trip
            TripEntity trip = TripEntity.builder()
                    .client(client)
                    .tenant(client.getTenant())
                    .tripPeriod(period)
                    .departureDate(LocalDate.now())
                    .returnDate(LocalDate.now())
                    .status(com.TripsManagement.TripsManagement.common.enums.TripStatusEnum.APPROVED)
                    .build();

            // Save trip - you'll need to implement save logic
            // tripRepository.save(trip);
        }

        // Update interaction record
        updateInteractionStatus(client, period, isConfirmed);
    }

    /**
     * Send lift confirmation message via WhatsApp
     */
    private void sendLiftConfirmationMessage(TenantEntity tenant, ClientEntity client,
            String messageText, TripEntity.TripPeriod period) {
        try {
            // Create WhatsApp interaction record
            WhatsAppInteractionEntity interaction = WhatsAppInteractionEntity.builder()
                    .tenant(tenant)
                    .client(client)
                    .interactionType(WhatsAppInteractionEntity.InteractionType.LIFT_CONFIRMATION)
                    .messageDirection(WhatsAppInteractionEntity.MessageDirection.OUTBOUND)
                    .message(messageText)
                    .status(WhatsAppInteractionEntity.InteractionStatus.PENDING)
                    .messageDate(LocalDateTime.now())
                    .build();

            whatsAppInteractionRepository.save(interaction);

            // Send message via WhatsApp

            TenantSettings settings = tenantSettingsService.getSettings(tenant.getId());
            if (settings != null && settings.getWhatsappBotPhone() != null) {
                WhatsAppMessageRequest request = new WhatsAppMessageRequest(
                        client.getPhoneNumber(),
                        messageText);
                notificationService.sendWhatsAppNotification(tenant.getId(), request);
            }
        } catch (Exception e) {
            // Log error - WhatsApp service might fail
            System.err
                    .println("Failed to send lift confirmation to client: " + client.getId() + " - " + e.getMessage());
        }
    }

    /**
     * Update interaction status after client response
     */
    private void updateInteractionStatus(ClientEntity client, TripEntity.TripPeriod period, boolean confirmed) {
        // Find pending interaction
        // Update status to RESPONDED
        // Store response
    }

    /**
     * Helper methods
     */
    private List<TenantEntity> getTenantsThatOfferLifts() {
        // Fetch tenants that have lifts enabled
        // This needs a repository implementation
        return List.of();
    }

    private List<ClientEntity> getAvailableClientsForTenant(TenantEntity tenant) {
        // Fetch active clients for tenant that are available for lifts
        return List.of();
    }

    private String getTenantMorningTime(TenantEntity tenant) {
        TenantSettings settings = tenantSettingsService.getSettings(tenant.getId());
        return settings != null ? settings.getMorningPickupTime() : "05:00";
    }
}
