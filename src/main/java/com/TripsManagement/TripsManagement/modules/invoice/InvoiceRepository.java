package com.TripsManagement.TripsManagement.modules.invoice;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InvoiceRepository extends JpaRepository<InvoiceEntity, UUID> {

    List<InvoiceEntity> findByClientId(UUID clientId);

    Optional<InvoiceEntity> findByInvoiceNumberAndClientId(String invoiceNumber, UUID clientId);

    @Query("SELECT i FROM InvoiceEntity i WHERE i.client.id = :clientId AND i.invoiceMonth = :month")
    Optional<InvoiceEntity> findByClientIdAndInvoiceMonth(@Param("clientId") UUID clientId,
            @Param("month") String month);

    @Query("SELECT i FROM InvoiceEntity i WHERE i.tenant.id = :tenantId AND i.status = 'UNPAID'")
    List<InvoiceEntity> findUnpaidInvoicesForTenant(@Param("tenantId") UUID tenantId);

    @Query("SELECT i FROM InvoiceEntity i WHERE i.tenant.id = :tenantId AND i.status = 'PARTIALLY_PAID'")
    List<InvoiceEntity> findPartiallyPaidInvoicesForTenant(@Param("tenantId") UUID tenantId);
}
