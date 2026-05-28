package com.TripsManagement.TripsManagement.modules.loan;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LoanRepository extends JpaRepository<LoanEntity, UUID> {

    List<LoanEntity> findByClientId(UUID clientId);

    @Query("SELECT l FROM LoanEntity l WHERE l.client.id = :clientId AND l.status = 'ACTIVE'")
    List<LoanEntity> findActiveLoansForClient(@Param("clientId") UUID clientId);

    @Query("SELECT l FROM LoanEntity l WHERE l.client.id = :clientId AND l.status = :status")
    List<LoanEntity> findByClientIdAndStatus(@Param("clientId") UUID clientId, @Param("status") String status);

    @Query("SELECT l FROM LoanEntity l WHERE l.tenant.id = :tenantId AND l.status = 'PENDING'")
    List<LoanEntity> findPendingLoansForTenant(@Param("tenantId") UUID tenantId);
}