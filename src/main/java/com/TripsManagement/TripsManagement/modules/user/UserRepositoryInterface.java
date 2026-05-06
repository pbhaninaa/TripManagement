package com.TripsManagement.TripsManagement.modules.user;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepositoryInterface extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByUsername(String username);
    Optional<UserEntity> findByEmail(String email);
    Optional<UserEntity> findByTenantIdAndEmail(Long tenantId, String email);
    Optional<UserEntity> findByIdAndTenantId(Long id, Long tenantId);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
