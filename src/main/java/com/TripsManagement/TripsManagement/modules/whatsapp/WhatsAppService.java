package com.TripsManagement.TripsManagement.modules.whatsapp;

import com.TripsManagement.TripsManagement.modules.client.ClientEntity;
import com.TripsManagement.TripsManagement.modules.route.Route;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class WhatsAppService {

    private final WhatsAppInteractionRepository whatsAppInteractionRepository;

    @Value("${twilio.accountSid:${twilio.account.sid:}}")
    private String accountSid;

    @Value("${twilio.authToken:${twilio.auth.token:}}")
    private String authToken;

    @Value("${twilio.whatsappNumber:${twilio.whatsapp.from:}}")
    private String fromWhatsAppNumber;

    @PostConstruct
    public void init() {
        if (accountSid != null && !accountSid.isEmpty() && authToken != null && !authToken.isEmpty()) {
            Twilio.init(accountSid, authToken);
            log.info("Twilio WhatsApp service initialized");
        } else {
            log.warn("Twilio credentials not configured - WhatsApp messages will not be sent");
        }
    }

    /**
     * Send morning confirmation message to client
     */
    public void sendMorningConfirmationMessage(ClientEntity client, Route route) {
        String messageBody = String.format(
            "Good morning %s! ☀️\n\n" +
            "Daily pickup check-in:\n" +
            "Route: %s\n" +
            "From: %s\n" +
            "To: %s\n" +
            "Pickup Time: %s\n\n" +
            "Reply with:\n" +
            "1 - Morning lift\n" +
            "2 - Evening lift\n" +
            "3 - Both lifts\n" +
            "4 - No lift today\n" +
            "5 - Loan menu",
            client.getName(),
            route.getRouteName(),
            route.getPickupLocation(),
            route.getDropoffLocation(),
            route.getMorningPickupTime().format(DateTimeFormatter.ofPattern("HH:mm"))
        );

        sendWhatsAppMessage(client.getPhoneNumber(), messageBody);
    }

    /**
     * Send afternoon pickup reminder to client
     */
    public void sendAfternoonReminderMessage(ClientEntity client, Route route) {
        String messageBody = String.format(
            "Hi %s 👋\n\n" +
            "Afternoon pickup reminder:\n" +
            "Route: %s\n" +
            "Pickup Time: %s\n" +
            "Pickup Location: %s\n\n" +
            "Reply with:\n" +
            "2 - Confirm evening lift\n" +
            "4 - Cancel today's lift\n" +
            "6 - Invoice menu",
            client.getName(),
            route.getRouteName(),
            route.getAfternoonPickupTime().format(DateTimeFormatter.ofPattern("HH:mm")),
            route.getDropoffLocation()
        );

        sendWhatsAppMessage(client.getPhoneNumber(), messageBody);
    }

    /**
     * Send confirmation receipt to client
     */
    public void sendConfirmationReceipt(ClientEntity client, boolean morningConfirmed, boolean afternoonConfirmed) {
        StringBuilder message = new StringBuilder("Thank you for your confirmation!\n\n");

        if (morningConfirmed) {
            message.append("✓ Morning lift confirmed\n");
        }
        if (afternoonConfirmed) {
            message.append("✓ Afternoon lift confirmed\n");
        }

        message.append("\nSee you soon!");

        sendWhatsAppMessage(client.getPhoneNumber(), message.toString());
    }

    /**
     * Send cancellation confirmation to client
     */
    public void sendCancellationConfirmation(ClientEntity client, String period) {
        String message = String.format(
            "Your %s lift has been cancelled.\n\n" +
            "If you need to rebook, please contact your lift provider.",
            period
        );

        sendWhatsAppMessage(client.getPhoneNumber(), message);
    }

    /**
     * Send monthly statement to client
     */
    public void sendMonthlyStatement(ClientEntity client, String statementDetails) {
        String message = String.format(
            "Hi %s,\n\n" +
            "Your monthly statement:\n\n" +
            "%s\n\n" +
            "Thank you for using our service!",
            client.getName(),
            statementDetails
        );

        sendWhatsAppMessage(client.getPhoneNumber(), message);
    }

    /**
     * Send generic text message to a client.
     */
    public void sendTextMessage(ClientEntity client, String message) {
        sendWhatsAppMessage(client.getPhoneNumber(), message);
    }

    /**
     * Internal method to send WhatsApp message via Twilio
     */
    private void sendWhatsAppMessage(String toPhoneNumber, String messageBody) {
        try {
            if (accountSid == null || accountSid.isEmpty()) {
                log.warn("Twilio not configured - Message not sent to {}: {}", toPhoneNumber, messageBody);
                return;
            }

            // Ensure phone number is in WhatsApp format
            String whatsappTo = toPhoneNumber.startsWith("whatsapp:")
                ? toPhoneNumber
                : "whatsapp:" + toPhoneNumber;

            Message message = Message.creator(
                new PhoneNumber(whatsappTo),
                new PhoneNumber(normalizeToWhatsAppFormat(fromWhatsAppNumber)),
                messageBody
            ).create();

            log.info("WhatsApp message sent successfully. SID: {}", message.getSid());
        } catch (Exception e) {
            log.error("Failed to send WhatsApp message to {}", toPhoneNumber, e);
        }
    }

    public boolean hasProcessedInboundMessage(UUID tenantId, String providerMessageId) {
        if (providerMessageId == null || providerMessageId.isBlank()) {
            return false;
        }
        return whatsAppInteractionRepository.existsByTenantIdAndProviderMessageId(tenantId, providerMessageId);
    }

    public void recordInboundInteraction(
            UUID tenantId,
            ClientEntity client,
            String providerMessageId,
            String response,
            WhatsAppInteractionEntity.InteractionStatus status
    ) {
        if (providerMessageId == null || providerMessageId.isBlank()) {
            return;
        }

        if (hasProcessedInboundMessage(tenantId, providerMessageId)) {
            return;
        }

        WhatsAppInteractionEntity interaction = WhatsAppInteractionEntity.builder()
                .tenant(client.getTenant())
                .client(client)
                .interactionType(WhatsAppInteractionEntity.InteractionType.LIFT_CONFIRMATION)
                .messageDirection(WhatsAppInteractionEntity.MessageDirection.INBOUND)
                .message(response)
                .status(status)
                .providerMessageId(providerMessageId)
                .build();

        whatsAppInteractionRepository.save(interaction);
    }

    public void setPendingConversationState(
            ClientEntity client,
            WhatsAppInteractionEntity.InteractionType interactionType,
            String stateKey
    ) {
        clearPendingConversationState(client);
        WhatsAppInteractionEntity interaction = WhatsAppInteractionEntity.builder()
                .tenant(client.getTenant())
                .client(client)
                .interactionType(interactionType)
                .messageDirection(WhatsAppInteractionEntity.MessageDirection.OUTBOUND)
                .message("STATE:" + stateKey)
                .status(WhatsAppInteractionEntity.InteractionStatus.PENDING)
                .messageDate(LocalDateTime.now())
                .build();
        whatsAppInteractionRepository.save(interaction);
    }

    public Optional<String> getPendingConversationState(ClientEntity client) {
        return whatsAppInteractionRepository
                .findTopByClientIdAndStatusOrderByMessageDateDesc(
                        client.getId(),
                        WhatsAppInteractionEntity.InteractionStatus.PENDING
                )
                .map(WhatsAppInteractionEntity::getMessage)
                .filter(msg -> msg != null && msg.startsWith("STATE:"))
                .map(msg -> msg.substring("STATE:".length()));
    }

    public void clearPendingConversationState(ClientEntity client) {
        whatsAppInteractionRepository
                .findTopByClientIdAndStatusOrderByMessageDateDesc(
                        client.getId(),
                        WhatsAppInteractionEntity.InteractionStatus.PENDING
                )
                .ifPresent(interaction -> {
                    interaction.setStatus(WhatsAppInteractionEntity.InteractionStatus.PROCESSED);
                    interaction.setResponseDate(LocalDateTime.now());
                    whatsAppInteractionRepository.save(interaction);
                });
    }

    private String normalizeToWhatsAppFormat(String phone) {
        String value = phone == null ? "" : phone.trim();
        return value.startsWith("whatsapp:") ? value : "whatsapp:" + value;
    }
}
