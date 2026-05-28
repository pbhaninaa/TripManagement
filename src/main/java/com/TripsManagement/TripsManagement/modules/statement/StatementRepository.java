package com.TripsManagement.TripsManagement.modules.statement;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.YearMonth;
import java.util.Optional;
import java.util.UUID;

public interface StatementRepository extends JpaRepository<MonthlyStatement, Long> {
    Optional<MonthlyStatement> findByClientIdAndMonth(UUID clientId, YearMonth month);
}