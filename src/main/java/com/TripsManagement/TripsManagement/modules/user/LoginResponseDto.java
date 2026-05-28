package com.TripsManagement.TripsManagement.modules.user;

import lombok.Builder;
import java.util.List;
import java.util.UUID;

@Builder
public record LoginResponseDto(
    String token,
    UUID userId,
    String username,
    String email,
    String fullName,
    UUID tenantId,
    List<String> roles
) {}
