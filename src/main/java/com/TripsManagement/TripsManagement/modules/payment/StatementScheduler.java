package com.TripsManagement.TripsManagement.modules.payment;

import com.TripsManagement.TripsManagement.modules.client.ClientEntity;
import com.TripsManagement.TripsManagement.modules.client.ClientRepository;
import com.TripsManagement.TripsManagement.modules.loan.LoanEntity;
import com.TripsManagement.TripsManagement.modules.loan.LoanRepository;
import com.TripsManagement.TripsManagement.modules.statement.MonthlyStatement;
import com.TripsManagement.TripsManagement.modules.statement.StatementRepository;
import com.TripsManagement.TripsManagement.common.StatementStatus;
import com.TripsManagement.TripsManagement.modules.statement.StatementService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class StatementScheduler {

    private final StatementService statementService;
    private final ClientRepository clientRepository;
    private final LoanRepository loanRepository;
    private final StatementRepository statementRepository;

    // Runs on 1st day of every month at 00:00
    @Scheduled(cron = "0 0 0 1 * ?")
    public void generate() {

        YearMonth currentMonth = YearMonth.now();

        List<ClientEntity> clients = clientRepository.findAll();

        for (ClientEntity client : clients) {

            // ===============================
            // CHECK IF STATEMENT EXISTS
            // ===============================
            Optional<MonthlyStatement> existing =
                    statementRepository.findByClientIdAndMonth(
                            client.getId(),
                            YearMonth.parse(currentMonth.toString())
                    );

            if (existing.isPresent()) {
                continue; // avoid duplicates
            }

            // ===============================
            // GET ACTIVE LOAN
            // ===============================
            List<LoanEntity> loans = loanRepository.findByClientId(client.getId());

            BigDecimal loanInstallmentTotal = BigDecimal.ZERO;

            for (LoanEntity loan : loans) {
                if (loan.getMonthlyInstallment() != null) {
                    loanInstallmentTotal = loanInstallmentTotal.add(loan.getMonthlyInstallment());
                }
            }

            // ===============================
            // TRIP TOTAL (PLACEHOLDER)
            // ===============================
            BigDecimal tripTotal = BigDecimal.ZERO;

            // TODO: Replace with TripBookingRepository query
            // tripTotal = tripRepo.sumByClientAndMonth(...)

            // ===============================
            // CREATE STATEMENT
            // ===============================
            MonthlyStatement statement = new MonthlyStatement();

            statement.setClient(client);
            statement.setMonth(currentMonth.toString());

            statement.setLoanAmount(loanInstallmentTotal);
            statement.setTripAmount(tripTotal);

            BigDecimal total = loanInstallmentTotal.add(tripTotal);

            statement.setTotalAmount(total);
            statement.setAmountPaid(BigDecimal.ZERO);
            statement.setBalance(total);

            statement.setStatus(StatementStatus.OPEN);

            statementRepository.save(statement);
        }
    }
}