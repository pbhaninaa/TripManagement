package com.TripsManagement.TripsManagement.modules.statement;

import com.TripsManagement.TripsManagement.common.StatementStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class StatementService {

    private final StatementRepository repo;

    public MonthlyStatement create(MonthlyStatement statement) {

        BigDecimal loan = statement.getLoanAmount() != null
                ? statement.getLoanAmount()
                : BigDecimal.ZERO;

        BigDecimal trip = statement.getTripAmount() != null
                ? statement.getTripAmount()
                : BigDecimal.ZERO;

        BigDecimal total = loan.add(trip);

        statement.setTotalAmount(total);
        statement.setBalance(total);
        statement.setAmountPaid(BigDecimal.ZERO);
        statement.setStatus(StatementStatus.OPEN);

        return repo.save(statement);
    }
}