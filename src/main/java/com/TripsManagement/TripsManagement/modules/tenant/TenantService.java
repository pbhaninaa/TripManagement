package com.TripsManagement.TripsManagement.modules.tenant;

import com.TripsManagement.TripsManagement.common.enums.RoleTypeEnum;
import com.TripsManagement.TripsManagement.common.exceptions.ConflictException;
import com.TripsManagement.TripsManagement.common.exceptions.ResourceNotFoundException;
import com.TripsManagement.TripsManagement.modules.notification.NotificationService;
import com.TripsManagement.TripsManagement.modules.notification.WhatsAppMessageRequest;
import com.TripsManagement.TripsManagement.modules.role.RoleEntity;
import com.TripsManagement.TripsManagement.modules.role.RoleRepository;
import com.TripsManagement.TripsManagement.modules.user.UserEntity;
import com.TripsManagement.TripsManagement.modules.user.UserRepositoryInterface;
import com.TripsManagement.TripsManagement.modules.whatsapp.WhatsAppService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository tenantRepository;
    private final UserRepositoryInterface userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;

    public List<TenantEntity> getAllTenants() {
        return tenantRepository.findAll();
    }

    public TenantEntity getTenantById(UUID id) {
        return tenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + id));
    }

    @Transactional
    public TenantResponseDto createTenant(CreateTenantRequest request, UUID createdByUserId) {
        // Check if code already exists
        if (tenantRepository.existsByCode(request.code())) {
            throw new ConflictException("Tenant with code " + request.code() + " already exists");
        }

        // Create tenant
        TenantEntity tenant = TenantEntity.builder()
                .name(request.name())
                .code(request.code())
                .contactEmail(request.contactEmail())
                .contactPhone(request.contactPhone())
                .isActive(true)
                .build();

        tenant = tenantRepository.save(tenant);
          // Create tenant admin user
        if (request.adminEmail() != null && request.adminPassword() != null) {
            createTenantAdmin(tenant, request);
        }
        WhatsAppMessageRequest whatsAppMessageRequest = new WhatsAppMessageRequest(tenant.getContactPhone(), "Welcome to " + tenant.getName() + "!");

        notificationService.sendWhatsAppNotification(tenant.getId(), whatsAppMessageRequest);

        return mapToResponse(tenant);
    }

    @Transactional
    public UserEntity createTenantAdmin(TenantEntity tenant, CreateTenantRequest request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.adminEmail())) {
            throw new ConflictException("User with email " + request.adminEmail() + " already exists");
        }

        RoleEntity tenantAdminRole = roleRepository.findByName(RoleTypeEnum.TENANT_ADMIN.name())
                .orElseThrow(() -> new RuntimeException("Tenant Admin role not found"));

        UserEntity admin = UserEntity.builder()
                .tenant(tenant)
                .username(request.adminEmail().split("@")[0])
                .fullName(request.adminName() != null ? request.adminName() : "Tenant Admin")
                .email(request.adminEmail())
                .passwordHash(passwordEncoder.encode(request.adminPassword()))
                .phoneNumber(request.adminPhone())
                .isActive(true)
                .roles(Set.of(tenantAdminRole))
                .build();

        return userRepository.save(admin);
    }

    @Transactional
    public TenantResponseDto updateTenant(UUID id, UpdateTenantRequest request) {
        TenantEntity tenant = getTenantById(id);

        if (request.name() != null) tenant.setName(request.name());
        if (request.contactEmail() != null) tenant.setContactEmail(request.contactEmail());
        if (request.contactPhone() != null) tenant.setContactPhone(request.contactPhone());
        if (request.isActive() != null) tenant.setIsActive(request.isActive());

        tenant = tenantRepository.save(tenant);
        return mapToResponse(tenant);
    }

    public void deleteTenant(UUID id) {
        TenantEntity tenant = getTenantById(id);
        tenant.setIsActive(false);
        tenantRepository.save(tenant);
    }

    private TenantResponseDto mapToResponse(TenantEntity tenant) {
        return new TenantResponseDto(
                tenant.getId(),
                tenant.getName(),
                tenant.getCode(),
                tenant.getIsActive(),
                tenant.getContactEmail(),
                tenant.getContactPhone(),
                tenant.getCreatedAt(),
                tenant.getUpdatedAt()
        );
    }
}
