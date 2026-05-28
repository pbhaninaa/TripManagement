package com.TripsManagement.TripsManagement.modules.loan;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LoanConfigurationRepository extends JpaRepository<LoanConfiguration, UUID> {

    Optional<LoanConfiguration> findByTenantId(UUID tenantId);

    boolean existsByTenantId(UUID tenantId);
}
