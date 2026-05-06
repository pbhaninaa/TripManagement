package com.TripsManagement.TripsManagement.modules.loan;

import com.TripsManagement.TripsManagement.common.LoanStatus;
import com.TripsManagement.TripsManagement.modules.client.Client;
import com.TripsManagement.TripsManagement.modules.client.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class LoanService {

    private final LoanRepository repo;
    private final ClientRepository clientRepo;

    public Loan create(Long clientId, Loan loan) {

        Client client = clientRepo.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        // ===============================
        // SAFE VALUES
        // ===============================
        BigDecimal amount = loan.getAmount() != null
                ? loan.getAmount()
                : BigDecimal.ZERO;

        BigDecimal loanLimit = client.getLoanLimit() != null
                ? client.getLoanLimit()
                : BigDecimal.ZERO;

        BigDecimal totalAmount = loan.getTotalAmount() != null
                ? loan.getTotalAmount()
                : amount;

        // ===============================
        // LIMIT CHECK (CORRECT WAY)
        // ===============================
        if (amount.compareTo(loanLimit) > 0) {
            throw new RuntimeException("Loan exceeds limit");
        }

        // ===============================
        // MONTHLY INSTALLMENT CALCULATION
        // ===============================
        BigDecimal months = BigDecimal.valueOf(loan.getMonths());

        if (months.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid loan duration");
        }

        BigDecimal monthlyInstallment = totalAmount
                .divide(months, 2, RoundingMode.HALF_UP);

        // ===============================
        // SET VALUES
        // ===============================
        loan.setClient(client);
        loan.setMonthlyInstallment(monthlyInstallment);
        loan.setStatus(LoanStatus.PENDING);

        return repo.save(loan);
    }
}