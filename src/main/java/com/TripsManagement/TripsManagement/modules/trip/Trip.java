package com.TripsManagement.TripsManagement.modules.trip;

import com.TripsManagement.TripsManagement.common.BaseEntity;
import jakarta.persistence.Entity;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Data
public class Trip extends BaseEntity {

    private String destination;
    private BigDecimal price;
    private LocalDate tripDate;
    private Integer availableSeats;
}