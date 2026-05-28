package com.TripsManagement.TripsManagement.modules.payment;

import com.TripsManagement.TripsManagement.common.BaseEntity;
import com.TripsManagement.TripsManagement.modules.client.ClientEntity;
import com.TripsManagement.TripsManagement.modules.statement.MonthlyStatement;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Data
public class Payment extends BaseEntity {

    @ManyToOne
    private ClientEntity client;

    @ManyToOne
    @JoinColumn(name = "statement_id")
    private MonthlyStatement statement;

    private BigDecimal amount;
    private LocalDate paymentDate;
}