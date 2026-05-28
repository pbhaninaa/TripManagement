package com.TripsManagement.TripsManagement.modules.trip;

import com.TripsManagement.TripsManagement.common.enums.TripStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TripRepository extends JpaRepository<TripEntity, UUID> {
    @Query("""
    SELECT t
    FROM TripEntity t
    WHERE t.customer.id = :customerId
    AND t.departureDate >= :startDate
    AND t.departureDate < :endDate
""")

    List<TripEntity> findTripsForClientInMonth(
            @Param("customerId") UUID customerId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
    @Query("""
    SELECT t
    FROM TripEntity t
    WHERE t.customer.id = :customerId
    AND t.departureDate >= :startDate
    AND t.departureDate < :endDate
""")
    List<TripEntity> findTripsForClientInRange(
            @Param("customerId") UUID customerId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
    // =========================
    // COUNT QUERIES (VALID DERIVED)
    // =========================

    long countByStatus(TripStatusEnum status);

    long countByCustomer_Tenant_Id(UUID tenantId);

    long countByCustomer_Tenant_IdAndStatus(UUID tenantId, TripStatusEnum status);

    long countByCustomerId(UUID customerId);

    long countByCustomerIdAndStatus(UUID customerId, TripStatusEnum status);

    List<TripEntity> findByCustomer_Tenant_IdAndStatus(UUID tenantId, TripStatusEnum status);

    org.springframework.data.domain.Page<TripEntity> findAllByCustomer_Tenant_Id(
            UUID tenantId,
            org.springframework.data.domain.Pageable pageable
    );

    // =========================
    // PLATFORM DASHBOARD
    // =========================

    @Query("""
        SELECT COALESCE(SUM(t.loanAmount), 0)
        FROM TripEntity t
    """)
    BigDecimal sumTotalLoanAmount();

    // =========================
    // TENANT DASHBOARD
    // =========================

    @Query("""
        SELECT COALESCE(SUM(t.loanAmount), 0)
        FROM TripEntity t
        WHERE t.customer.tenant.id = :tenantId
    """)
    BigDecimal sumTotalLoanAmountByTenantId(@Param("tenantId") UUID tenantId);

    @Query("""
        SELECT COALESCE(SUM(t.loanAmount), 0)
        FROM TripEntity t
        WHERE t.customer.tenant.id = :tenantId
        AND t.status = :status
    """)
    BigDecimal sumLoanAmountByTenantIdAndStatus(
            @Param("tenantId") UUID tenantId,
            @Param("status") TripStatusEnum status
    );

    // =========================
    // CUSTOMER DASHBOARD
    // =========================

    @Query("""
        SELECT COALESCE(SUM(t.loanAmount), 0)
        FROM TripEntity t
        WHERE t.customer.id = :customerId
    """)
    BigDecimal sumLoanAmountByCustomerId(@Param("customerId") UUID customerId);

    @Query("""
        SELECT COALESCE(SUM(t.loanAmount), 0)
        FROM TripEntity t
        WHERE t.customer.id = :customerId
        AND t.status <> com.TripsManagement.TripsManagement.common.enums.TripStatusEnum.COMPLETED
    """)
    BigDecimal sumActiveLoanAmountByCustomerId(@Param("customerId") UUID customerId);

   Optional<TripEntity> findByIdAndCustomerTenantId(UUID tripId, UUID tenantId);
}