package com.TripsManagement.TripsManagement.modules.tenant;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TenantRepository extends JpaRepository<TenantEntity, Long> {
    Optional<TenantEntity> findByCodeAndIsActiveTrue(String code);
}
