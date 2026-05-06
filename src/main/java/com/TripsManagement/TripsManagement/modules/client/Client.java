package com.TripsManagement.TripsManagement.modules.client;

import com.TripsManagement.TripsManagement.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Table(name = "clients")
@Data
public class Client extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String phoneNumber;

    private BigDecimal loanLimit;

    private BigDecimal maxMonthlyCommitment;
}