package com.TripsManagement.TripsManagement.modules.payment;

import com.TripsManagement.TripsManagement.common.StatementStatus;
import com.TripsManagement.TripsManagement.modules.statement.MonthlyStatement;
import com.TripsManagement.TripsManagement.modules.statement.StatementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepo;
    private final StatementRepository statementRepo;

    public Payment pay(Long statementId, Payment payment) {

        MonthlyStatement statement = statementRepo.findById(statementId)
                .orElseThrow(() -> new RuntimeException("Statement not found"));

        // ===============================
        // SAFE NULL HANDLING
        // ===============================
        BigDecimal currentPaid = Optional.ofNullable(statement.getAmountPaid())
                .orElse(BigDecimal.ZERO);

        BigDecimal currentBalance = Optional.ofNullable(statement.getBalance())
                .orElse(BigDecimal.ZERO);

        BigDecimal paymentAmount = Optional.ofNullable(payment.getAmount())
                .orElse(BigDecimal.ZERO);

        // ===============================
        // CALCULATIONS (FIXED)
        // ===============================
        statement.setAmountPaid(
                currentPaid.add(paymentAmount)
        );

        statement.setBalance(
                currentBalance.subtract(paymentAmount)
        );

        // ===============================
        // STATUS UPDATE
        // ===============================
        if (statement.getBalance().compareTo(BigDecimal.ZERO) <= 0) {
            statement.setStatus(StatementStatus.PAID);
        } else {
            statement.setStatus(StatementStatus.PARTIALLY_PAID);
        }

        payment.setStatement(statement);

        statementRepo.save(statement);
        return paymentRepo.save(payment);
    }
}