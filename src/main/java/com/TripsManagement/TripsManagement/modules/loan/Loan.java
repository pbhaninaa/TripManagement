package com.TripsManagement.TripsManagement.modules.loan;

import com.TripsManagement.TripsManagement.common.BaseEntity;
import com.TripsManagement.TripsManagement.common.LoanStatus;
import com.TripsManagement.TripsManagement.modules.client.Client;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Table(name = "loans")
@Data
public class Loan extends BaseEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "client_id")
    private Client client;

    @Column(nullable = false)
    private BigDecimal amount;

    private BigDecimal totalAmount;

    private Integer months;

    private BigDecimal monthlyInstallment;

    @Enumerated(EnumType.STRING)
    private LoanStatus status;
}