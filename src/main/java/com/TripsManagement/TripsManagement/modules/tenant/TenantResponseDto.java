package com.TripsManagement.TripsManagement.modules.tenant;

import java.time.LocalDateTime;
import java.util.UUID;

public record TenantResponseDto(
        UUID id,
        String name,
        String code,
        Boolean isActive,
        String contactEmail,
        String contactPhone,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
