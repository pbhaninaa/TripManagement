package com.TripsManagement.TripsManagement.modules.tenant;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TenantRepository extends JpaRepository<TenantEntity, UUID> {
    Optional<TenantEntity> findByCodeAndIsActiveTrue(String code);
    boolean existsByCode(String code);
    long countByIsActiveTrue();
}
