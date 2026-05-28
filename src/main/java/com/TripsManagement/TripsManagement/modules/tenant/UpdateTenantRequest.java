package com.TripsManagement.TripsManagement.modules.tenant;

import jakarta.validation.constraints.Email;

public record UpdateTenantRequest(
        String name,
        @Email String contactEmail,
        String contactPhone,
        Boolean isActive
) {}
