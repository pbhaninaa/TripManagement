package com.TripsManagement.TripsManagement.modules.messaging;

import lombok.Data;

@Data
public class WhatsAppIncomingMessage {
    private String from;
    private String body;
}