package com.TripsManagement.TripsManagement.modules.user;

import lombok.Builder;
import java.util.List;

@Builder
public record LoginResponseDto(
    String token,
    Long userId,
    String username,
    String email,
    String fullName,
    Long tenantId,
    List<String> roles
) {}
