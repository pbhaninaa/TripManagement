package com.TripsManagement.TripsManagement.modules.trip;

import com.TripsManagement.TripsManagement.common.enums.TripStatusEnum;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record TripResponseDto(
        UUID id,
        UUID customerId,
        String customerName,
        String destination,
        LocalDate departureDate,
        LocalDate returnDate,
        BigDecimal loanAmount,
        BigDecimal interestRate,
        BigDecimal totalAmount,
        TripStatusEnum status,
        UUID createdById,
        String createdByName,
        UUID approvedById,
        String approvedByName,
        LocalDateTime approvedAt,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
