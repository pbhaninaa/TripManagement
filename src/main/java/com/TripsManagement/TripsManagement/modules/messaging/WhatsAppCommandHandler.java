package com.TripsManagement.TripsManagement.modules.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WhatsAppCommandHandler {

    private final MessagingFacade messagingFacade;

    public void handle(String from, String message) {

        message = message.toLowerCase();

        if (message.contains("balance")) {
            messagingFacade.sendMessage(from, "Fetching your balance...");
        }

        else if (message.startsWith("loan")) {
            messagingFacade.sendMessage(from, "Send loan amount.");
        }

        else {
            messagingFacade.sendMessage(from, "Unknown command.");
        }
    }
}