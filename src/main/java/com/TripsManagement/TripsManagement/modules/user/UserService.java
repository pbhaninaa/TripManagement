package com.TripsManagement.TripsManagement.modules.user;

import com.TripsManagement.TripsManagement.common.exceptions.ResourceNotFoundException;
import com.TripsManagement.TripsManagement.modules.audit.AuditLog;
import com.TripsManagement.TripsManagement.modules.audit.AuditLogRepository;
import com.TripsManagement.TripsManagement.modules.role.RoleEntity;
import com.TripsManagement.TripsManagement.modules.role.RoleRepository;
import com.TripsManagement.TripsManagement.modules.tenant.TenantContextManager;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantRepository;
import com.TripsManagement.TripsManagement.security.JwtTokenService;
import com.TripsManagement.TripsManagement.security.SecurityUserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepositoryInterface userRepository;
    private final TenantRepository tenantRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtService;
    private final AuditLogRepository auditLogRepository;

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
                roleRepository.findAllById(request.roleIds())
        );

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
    public LoginResponseDto login(LoginRequest request) {
        UserEntity user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));

        if (!user.getIsActive()) {
            throw new BadCredentialsException("Account is disabled");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        // Set tenant context
        TenantContextManager.setTenantId(user.getTenant().getId());

        // Log action
        logAudit(user.getId(), "USER_LOGIN", "User logged in: " + user.getUsername());

        // Generate JWT
        SecurityUserPrincipal principal = new SecurityUserPrincipal(user);
        String token = jwtService.generateToken(principal);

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

    public UserEntity getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void logAudit(Long userId, String action, String details) {
        AuditLog log = AuditLog.builder()
                .userId(userId)
                .action(action)
                .entityType("USER")
                .details(details)
                .timestamp(LocalDateTime.now())
                .tenantId(TenantContextManager.getTenantId())
                .build();
        auditLogRepository.save(log);
    }
}
