package com.TripsManagement.TripsManagement.modules.trip;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateTripRequest(
    @NotNull UUID customerId,
    @NotBlank String destination,
    @NotNull @FutureOrPresent LocalDate departureDate,
    @NotNull LocalDate returnDate,
    @NotNull @DecimalMin("0.01") BigDecimal loanAmount,
    @NotNull @DecimalMin("0.0") BigDecimal interestRate,
    String notes
) {}
