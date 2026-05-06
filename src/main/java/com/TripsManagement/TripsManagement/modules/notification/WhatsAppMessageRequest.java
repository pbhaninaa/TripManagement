package com.TripsManagement.TripsManagement.modules.notification;

import jakarta.validation.constraints.NotBlank;

public record WhatsAppMessageRequest(
    @NotBlank String to,
    @NotBlank String message
) {}
