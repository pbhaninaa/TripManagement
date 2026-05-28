package com.TripsManagement.TripsManagement.modules.tenant;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateTenantRequest(
        @NotBlank String name,
        @NotBlank String code,
        @Email String contactEmail,
        String contactPhone,
        @Email String adminEmail,
        String adminName,
        String adminPhone,
        String adminPassword
) {}
