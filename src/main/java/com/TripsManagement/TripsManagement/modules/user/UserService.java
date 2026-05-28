package com.TripsManagement.TripsManagement.modules.user;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.TripsManagement.TripsManagement.services.TwilioWhatsAppService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.TripsManagement.TripsManagement.common.exceptions.ResourceNotFoundException;
import com.TripsManagement.TripsManagement.modules.audit.AuditLog;
import com.TripsManagement.TripsManagement.modules.audit.AuditLogRepository;
import com.TripsManagement.TripsManagement.modules.notification.NotificationService;
import com.TripsManagement.TripsManagement.modules.notification.WhatsAppMessageRequest;
import com.TripsManagement.TripsManagement.modules.role.RoleEntity;
import com.TripsManagement.TripsManagement.modules.role.RoleRepository;
import com.TripsManagement.TripsManagement.modules.tenant.TenantContextManager;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantRepository;
import com.TripsManagement.TripsManagement.security.JwtTokenService;
import com.TripsManagement.TripsManagement.security.SecurityUserPrincipal;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepositoryInterface userRepository;
    private final TenantRepository tenantRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtService;
    private final AuditLogRepository auditLogRepository;
    private final NotificationService notificationService;
    private final TwilioWhatsAppService twilioWhatsAppService;


    @Transactional
    public LoginResponseDto register(RegisterUserRequest request) {
        // Validate tenant exists
        TenantEntity tenant = tenantRepository.findById(request.tenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        // Check if username exists
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username already exists");
        }

        // Check if email exists
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists");
        }

        // Fetch roles
        Set<RoleEntity> roles = Set.copyOf(
                roleRepository.findAllById(request.roleIds()));

        if (roles.size() != request.roleIds().size()) {
            throw new ResourceNotFoundException("One or more roles not found");
        }

        // Create user
        UserEntity user = UserEntity.builder()
                .username(request.username())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .phoneNumber(request.phoneNumber())
                .tenant(tenant)
                .roles(roles)
                .isActive(true)
                .build();

        UserEntity savedUser = userRepository.save(user);

        // Log action
        logAudit(savedUser.getId(), "USER_REGISTERED", "User registered: " + savedUser.getUsername());

        // Generate JWT
        SecurityUserPrincipal principal = new SecurityUserPrincipal(savedUser);
        String token = jwtService.generateToken(principal);

        return LoginResponseDto.builder()
                .token(token)
                .userId(savedUser.getId())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .fullName(savedUser.getFullName())
                .tenantId(savedUser.getTenant().getId())
                .roles(savedUser.getRoles().stream().map(RoleEntity::getName).toList())
                .build();
    }

    @Transactional
    public UserResponseDto createUser(
            CreateUserRequest request,
            UUID tenantId,
            UUID createdByUserId) {

        UserEntity user = new UserEntity();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName());
        user.setPhoneNumber(request.phoneNumber());

        user.setTenant(
                tenantRepository.findById(tenantId)
                        .orElseThrow(() -> new ResourceNotFoundException("Tenant not found")));

        user.setRoles(request.roleNames());

        userRepository.save(user);

        // AUDIT LOG
        logAudit(
                createdByUserId,
                "USER_CREATED",
                "Created user: " + user.getUsername());

        UserResponseDto userResponseDto = mapUserEntityToResponseDto(user);

        String message = String.format(
                "Hi %s, welcome to our platform! Your account has been created successfully.",
                user.getFullName());

        WhatsAppMessageRequest whatsAppMessageRequest = new WhatsAppMessageRequest(
                user.getPhoneNumber(),
                message);

        notificationService.sendWhatsAppNotification(
                user.getTenant().getId(),
                whatsAppMessageRequest);

        return userResponseDto;
    }

    @Transactional
    public LoginResponseDto login(LoginRequest request) {
        UserEntity user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));

        if (!user.getIsActive()) {
            throw new BadCredentialsException("Account is disabled");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }
//twilioWhatsAppService.sendMessage("+27782141216","Testing whatsapp");
          // Set tenant context
        TenantContextManager.setTenantId(user.getTenant().getId());

        // Log action
        logAudit(user.getId(), "USER_LOGIN", "User logged in: " + user.getUsername());

        // Generate JWT
        SecurityUserPrincipal principal = new SecurityUserPrincipal(user);
        String token = jwtService.generateToken(principal);
//        notificationService.sendWhatsAppNotification(user.getTenant().getId(), new WhatsAppMessageRequest(user.getPhoneNumber(), "Testing whatsapp"));

        return LoginResponseDto.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .tenantId(user.getTenant().getId())
                .roles(user.getRoles().stream().map(RoleEntity::getName).toList())
                .build();
    }

    public UserEntity getUserById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void logAudit(UUID userId, String action, String details) {

        UserEntity user = userRepository.findById(userId).orElse(null);

        TenantEntity tenant = null;

        if (user != null) {
            tenant = user.getTenant();
        }

        AuditLog log = AuditLog.builder()
                .user(user)
                .tenant(tenant)
                .action(action)
                .entityType("USER")
                .details(details)
                .timestamp(LocalDateTime.now())
                .build();

        auditLogRepository.save(log);
    }

    public UserResponseDto updateUserStatus(UUID id, Boolean isActive, SecurityUserPrincipal principal) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setIsActive(isActive);
        userRepository.save(user);
        logAudit(
                principal.getId(),
                "USER_STATUS_UPDATED",
                "Updated status for user: " +
                        user.getUsername() +
                        " to " +
                        (isActive ? "ACTIVE" : "INACTIVE"));
        UserResponseDto userResponseDto = new UserResponseDto();
        userResponseDto.setUsername(user.getUsername());
        userResponseDto.setEmail(user.getEmail());
        userResponseDto.setFullName(user.getFullName());
        userResponseDto.setPhoneNumber(user.getPhoneNumber());
        userResponseDto.setTenantId(user.getTenant().getId());
        userResponseDto.setRoles(user.getRoles().stream().map(RoleEntity::getName).toList());
        userResponseDto.setIsActive(user.getIsActive());
        userResponseDto.setCreatedAt(user.getCreatedAt());
        userResponseDto.setId(user.getId());

        return userResponseDto;
    }

    public void deleteUser(UUID id, SecurityUserPrincipal principal) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        userRepository.delete(user);
        logAudit(principal.getId(), "USER_DELETED", "User deleted: " + user.getUsername());

    }

    public UserResponseDto getUserByIdWithAuthorization(
            UUID id,
            SecurityUserPrincipal principal) {

        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        logAudit(
                principal.getId(),
                "USER_VIEWED",
                "Viewed user: " + user.getUsername());

        return mapUserEntityToResponseDto(user);
    }

    public List<UserResponseDto> getUsersByTenantId(
            UUID tenantId,
            SecurityUserPrincipal principal) {

        logAudit(
                principal.getId(),
                "USERS_VIEWED",
                "Viewed users for tenant: " + tenantId);

        return userRepository.findByTenantId(tenantId)
                .stream()
                .map(this::mapUserEntityToResponseDto)
                .collect(Collectors.toList());
    }

    private UserResponseDto mapUserEntityToResponseDto(UserEntity user) {

        UserResponseDto dto = new UserResponseDto();

        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setCreatedAt(user.getCreatedAt());

        if (user.getTenant() != null) {
            dto.setTenantId(user.getTenant().getId());
        }

        dto.setRoles(
                user.getRoles()
                        .stream()
                        .map(RoleEntity::getName)
                        .toList());

        return dto;
    }
}
