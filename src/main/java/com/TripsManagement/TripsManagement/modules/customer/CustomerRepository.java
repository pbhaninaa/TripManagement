package com.TripsManagement.TripsManagement.modules.customer;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<CustomerEntity, UUID> {
    Page<CustomerEntity> findAllByTenantId(UUID tenantId, Pageable pageable);
    Optional<CustomerEntity> findByIdAndTenantId(UUID id, UUID tenantId);
    boolean existsByTenantIdAndEmail(UUID tenantId, String email);
    long countByTenantId(UUID tenantId);
    long countByTenantIdAndIsActiveTrue(UUID tenantId);
}
