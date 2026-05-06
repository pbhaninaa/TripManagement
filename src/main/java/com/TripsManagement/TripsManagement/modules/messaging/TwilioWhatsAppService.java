package com.TripsManagement.TripsManagement.modules.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TwilioWhatsAppService implements MessagingService {

    @Value("${twilio.whatsappNumber}")
    private String fromNumber;

    @Override
    public void sendMessage(String to, String message) {

        com.twilio.rest.api.v2010.account.Message.creator(
                new com.twilio.type.PhoneNumber("whatsapp:" + to),
                new com.twilio.type.PhoneNumber(fromNumber),
                message
        ).create();
    }
}