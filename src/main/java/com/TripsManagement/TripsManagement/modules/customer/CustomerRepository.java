package com.TripsManagement.TripsManagement.modules.customer;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<CustomerEntity, Long> {
    Page<CustomerEntity> findAllByTenantId(Long tenantId, Pageable pageable);
    Optional<CustomerEntity> findByIdAndTenantId(Long id, Long tenantId);
    boolean existsByTenantIdAndEmail(Long tenantId, String email);
}
