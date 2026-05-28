package com.TripsManagement.TripsManagement.modules.lift;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DailyLiftConfirmationRepository extends JpaRepository<DailyLiftConfirmation, UUID> {

    /**
     * Find confirmation for a specific client, route, and date
     */
    Optional<DailyLiftConfirmation> findByClientIdAndRouteIdAndLiftDate(
            UUID clientId, UUID routeId, LocalDate liftDate);

    /**
     * Find all confirmations for a route on a specific date
     */
    List<DailyLiftConfirmation> findByRouteIdAndLiftDate(UUID routeId, LocalDate liftDate);

    /**
     * Find all confirmations for a client within a date range
     */
    List<DailyLiftConfirmation> findByClientIdAndLiftDateBetween(
            UUID clientId, LocalDate startDate, LocalDate endDate);

    /**
     * Find all confirmations for a tenant's routes within a date range
     */
    @Query("SELECT dlc FROM DailyLiftConfirmation dlc " +
           "JOIN dlc.route r " +
           "WHERE r.tenant.id = :tenantId " +
           "AND dlc.liftDate BETWEEN :startDate AND :endDate")
    List<DailyLiftConfirmation> findByTenantIdAndDateRange(
            @Param("tenantId") UUID tenantId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * Find all pending confirmations for a specific date
     */
    List<DailyLiftConfirmation> findByLiftDateAndStatus(
            LocalDate liftDate, LiftConfirmationStatus status);

    /**
     * Count confirmed lifts for a client in a specific month
     */
    @Query("SELECT COUNT(dlc) FROM DailyLiftConfirmation dlc " +
           "WHERE dlc.client.id = :clientId " +
           "AND dlc.status = 'COMPLETED' " +
           "AND dlc.liftDate BETWEEN :startDate AND :endDate")
    Long countCompletedLiftsByClientAndDateRange(
            @Param("clientId") UUID clientId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
