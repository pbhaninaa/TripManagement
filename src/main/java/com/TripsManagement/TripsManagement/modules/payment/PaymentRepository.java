package com.TripsManagement.TripsManagement.modules.payment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<PaymentEntity, UUID> {

    List<PaymentEntity> findByInvoiceId(UUID invoiceId);

    List<PaymentEntity> findByClientId(UUID clientId);

    @Query("SELECT p FROM PaymentEntity p WHERE p.client.id = :clientId AND YEAR(p.paidOn) = :year AND MONTH(p.paidOn) = :month")
    List<PaymentEntity> findPaymentsForClientInMonth(@Param("clientId") UUID clientId, @Param("year") int year,
            @Param("month") int month);

    default List<PaymentEntity> findPaymentsForClientInMonth(UUID clientId, YearMonth month) {
        return findPaymentsForClientInMonth(clientId, month.getYear(), month.getMonthValue());
    }

    @Query("SELECT p FROM PaymentEntity p WHERE p.referenceNumber = :ref AND p.status = 'COMPLETED'")
    Optional<PaymentEntity> findByReferenceNumberAndCompleted(@Param("ref") String ref);
}