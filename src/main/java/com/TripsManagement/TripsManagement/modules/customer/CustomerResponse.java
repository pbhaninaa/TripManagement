package com.TripsManagement.TripsManagement.modules.customer;

import java.time.LocalDateTime;

public record CustomerResponse(
    Long id,
    String fullName,
    String email,
    String phoneNumber,
    String whatsappNumber,
    String address,
    Boolean isActive,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
