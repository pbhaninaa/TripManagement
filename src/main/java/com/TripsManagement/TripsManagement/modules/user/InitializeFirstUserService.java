package com.TripsManagement.TripsManagement.modules.user;

import com.TripsManagement.TripsManagement.common.enums.RoleTypeEnum;
import com.TripsManagement.TripsManagement.modules.role.RoleEntity;
import com.TripsManagement.TripsManagement.modules.role.RoleRepository;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "app.bootstrap.admin.enabled", havingValue = "true")
public class InitializeFirstUserService implements CommandLineRunner {

    private final UserRepositoryInterface userRepository;
    private final TenantRepository tenantRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap.admin.email:}")
    private String adminEmail;

    @Value("${app.bootstrap.admin.password:}")
    private String adminPassword;

    @Value("${app.bootstrap.admin.full-name:Platform Administrator}")
    private String adminFullName;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Users already exist. Skipping bootstrap admin initialization.");
            return;
        }

        if (adminEmail == null || adminEmail.isBlank() || adminPassword == null || adminPassword.isBlank()) {
            log.warn(
                    "Bootstrap admin is enabled but PLATFORM_ADMIN_EMAIL / PLATFORM_ADMIN_PASSWORD are not set. "
                            + "Skipping first-user creation."
            );
            return;
        }

        log.info("Creating bootstrap Platform Admin from environment configuration...");

        TenantEntity platformTenant = TenantEntity.builder()
                .name("Platform")
                .code("PLATFORM")
                .isActive(true)
                .contactEmail(adminEmail)
                .build();
        platformTenant = tenantRepository.save(platformTenant);

        createRoles();

        RoleEntity platformAdminRole = roleRepository.findByName(RoleTypeEnum.PLATFORM_ADMIN.name())
                .orElseThrow(() -> new RuntimeException("Platform Admin role not found"));

        UserEntity platformAdmin = UserEntity.builder()
                .tenant(platformTenant)
                .username(adminEmail)
                .fullName(adminFullName)
                .email(adminEmail)
                .passwordHash(passwordEncoder.encode(adminPassword))
                .isActive(true)
                .roles(Set.of(platformAdminRole))
                .build();

        userRepository.save(platformAdmin);
        log.info("Bootstrap Platform Admin created for email: {}", adminEmail);
    }

    private void createRoles() {
        for (RoleTypeEnum roleType : RoleTypeEnum.values()) {
            if (!roleRepository.existsByName(roleType.name())) {
                RoleEntity role = RoleEntity.builder()
                        .name(roleType.name())
                        .description(getDescription(roleType))
                        .build();
                roleRepository.save(role);
                log.info("Created role: {}", roleType.name());
            }
        }
    }

    private String getDescription(RoleTypeEnum roleType) {
        return switch (roleType) {
            case PLATFORM_ADMIN -> "Platform administrator with full system access";
            case TENANT_ADMIN -> "Tenant administrator managing their organization";
            case TENANT_MANAGER -> "Tenant manager handling operations";
            case TENANT_AGENT -> "Tenant agent for day-to-day tasks";
            case CLIENT -> "End customer with limited access";
        };
    }
}
