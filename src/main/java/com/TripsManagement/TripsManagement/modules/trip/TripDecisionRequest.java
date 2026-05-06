package com.TripsManagement.TripsManagement.modules.trip;

import jakarta.validation.constraints.NotBlank;

public record TripDecisionRequest(
    String notes
) {}
