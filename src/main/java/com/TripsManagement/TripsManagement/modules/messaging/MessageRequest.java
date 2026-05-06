package com.TripsManagement.TripsManagement.modules.messaging;

import lombok.Data;

@Data
public class MessageRequest {
    private String to;
    private String message;
}