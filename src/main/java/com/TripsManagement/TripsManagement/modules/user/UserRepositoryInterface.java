package com.TripsManagement.TripsManagement.modules.user;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepositoryInterface extends JpaRepository<UserEntity, UUID> {
    Optional<UserEntity> findByUsername(String username);
    Optional<UserEntity> findByEmail(String email);
    Optional<UserEntity> findByTenantIdAndEmail(UUID tenantId, String email);
    Optional<UserEntity> findByIdAndTenantId(UUID id, UUID tenantId);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    long countByTenantId(UUID tenantId);

    List<UserEntity> findByTenantId(UUID tenantId);
}
