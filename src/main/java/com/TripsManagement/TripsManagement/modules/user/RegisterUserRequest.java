package com.TripsManagement.TripsManagement.modules.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Set;

public record RegisterUserRequest(
    @NotNull Long tenantId,
    @NotBlank String username,
    @NotBlank String fullName,
    @Email @NotBlank String email,
    @NotBlank String password,
    String phoneNumber,
    @NotNull Set<Long> roleIds
) {}
