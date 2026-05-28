package com.TripsManagement.TripsManagement.modules.user;

import com.TripsManagement.TripsManagement.common.enums.RoleTypeEnum;
import com.TripsManagement.TripsManagement.modules.role.RoleEntity;
import com.TripsManagement.TripsManagement.modules.role.RoleRepository;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class InitializeFirstUserService implements CommandLineRunner {

    private final UserRepositoryInterface userRepository;
    private final TenantRepository tenantRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        // Check if platform admin already exists
        if (userRepository.count() > 0) {
            log.info("Users already exist. Skipping first user initialization.");
            return;
        }

        log.info("No users found. Creating default Platform Admin...");

        // Create platform tenant
        TenantEntity platformTenant = TenantEntity.builder()
                .name("Platform")
                .code("PLATFORM")
                .isActive(true)
                .contactEmail("admin@platform.com")
                .build();
        platformTenant = tenantRepository.save(platformTenant);

        // Create all roles
        createRoles();

        // Create platform admin
        RoleEntity platformAdminRole = roleRepository.findByName(RoleTypeEnum.PLATFORM_ADMIN.name())
                .orElseThrow(() -> new RuntimeException("Platform Admin role not found"));

        UserEntity platformAdmin = UserEntity.builder()
                .tenant(platformTenant)
                .username("Philasande Bhani")
                .fullName("Platform Administrator")
                .email("pbhanina@bhmail.com")
                .passwordHash(passwordEncoder.encode("Philas@12")) // Change this in production!
                .phoneNumber("+27782141216")
                .isActive(true)
                .roles(Set.of(platformAdminRole))
                .build();

        userRepository.save(platformAdmin);

        log.info("Platform Admin created successfully!");
        log.info("Username: admin");
        log.info("Password: admin123");
        log.info("IMPORTANT: Change the default password immediately!");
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
