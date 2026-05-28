package com.TripsManagement.TripsManagement.modules.statement;

import com.TripsManagement.TripsManagement.common.BaseEntity;
import com.TripsManagement.TripsManagement.common.StatementStatus;
import com.TripsManagement.TripsManagement.modules.client.ClientEntity;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.YearMonth;

@Entity
@Table(name = "monthly_statements")
@Data
public class MonthlyStatement extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private ClientEntity client;

    @Column(nullable = false)
    private String month; //

    private BigDecimal loanAmount;
    private BigDecimal tripAmount;

    private BigDecimal totalAmount;
    private BigDecimal amountPaid;
    private BigDecimal balance;

    @Enumerated(EnumType.STRING)
    private StatementStatus status;
}