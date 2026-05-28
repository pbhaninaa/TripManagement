package com.TripsManagement.TripsManagement.services;

import com.TripsManagement.TripsManagement.modules.messaging.MessagingService;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class TwilioWhatsAppService implements MessagingService {

    @Value("${twilio.whatsappNumber}")
    private String fromNumber;

    @Value("${twilio.enabled:true}")
    private boolean enabled;

    @Override
    public void sendMessage(String to, String message) {
        if (!enabled) {
            log.warn("Twilio sending skipped because twilio.enabled=false");
            return;
        }

        if (to == null || to.isBlank()) {
            throw new IllegalArgumentException("Recipient number is required");
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Message is required");
        }
        if (fromNumber == null || fromNumber.isBlank()) {
            throw new IllegalArgumentException("Twilio WhatsApp sender number is not configured");
        }

        String normalizedTo = normalizeWhatsAppNumber(to);
        String normalizedFrom = normalizeWhatsAppNumber(fromNumber);

        Message result = Message.creator(
                new PhoneNumber(normalizedTo),
                new PhoneNumber(normalizedFrom),
                message
        ).create();

        log.info("WhatsApp message sent successfully. sid={}, to={}", result.getSid(), normalizedTo);
    }

    private String normalizeWhatsAppNumber(String value) {
        String trimmed = value.trim();
        return trimmed.startsWith("whatsapp:") ? trimmed : "whatsapp:" + trimmed;
    }
}
