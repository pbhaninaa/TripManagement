package com.TripsManagement.TripsManagement.modules.customer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CustomerRequestRecord(
    @NotBlank String fullName,
    @Email String email,
    @NotBlank String phoneNumber,
    String whatsappNumber,
    String address
) {}
