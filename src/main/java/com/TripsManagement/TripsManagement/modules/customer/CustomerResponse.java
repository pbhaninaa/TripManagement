package com.TripsManagement.TripsManagement.modules.customer;

import java.time.LocalDateTime;
import java.util.UUID;

public record CustomerResponse(
    UUID id,
    String fullName,
    String email,
    String phoneNumber,
    String whatsappNumber,
    String address,
    Boolean isActive,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
