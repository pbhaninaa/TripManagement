package com.TripsManagement.TripsManagement.modules.customer;

import com.TripsManagement.TripsManagement.common.exceptions.ResourceNotFoundException;
import com.TripsManagement.TripsManagement.modules.audit.AuditLog;
import com.TripsManagement.TripsManagement.modules.audit.AuditLogRepository;
import com.TripsManagement.TripsManagement.modules.tenant.TenantContextManager;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantRepository;
import com.TripsManagement.TripsManagement.modules.user.UserEntity;
import com.TripsManagement.TripsManagement.modules.user.UserRepositoryInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final TenantRepository tenantRepository;
    private final AuditLogRepository auditLogRepository;
    private final UserRepositoryInterface userRepository;

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'AGENT')")
    public CustomerResponse createCustomer(CustomerRequestRecord request, UUID createdByUserId) {
        UUID tenantId = TenantContextManager.getTenantId();

        TenantEntity tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        if (customerRepository.existsByTenantIdAndEmail(tenantId, request.email())) {
            throw new IllegalArgumentException("Customer with this email already exists");
        }

        CustomerEntity customer = CustomerEntity.builder()
                .tenant(tenant)
                .fullName(request.fullName())
                .email(request.email())
                .phoneNumber(request.phoneNumber())
                .whatsappNumber(request.whatsappNumber())
                .address(request.address())
                .isActive(true)
                .build();

        CustomerEntity savedCustomer = customerRepository.save(customer);

        logAudit(createdByUserId, "CUSTOMER_CREATED", "Customer created: " + savedCustomer.getFullName());

        return mapToResponse(savedCustomer);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'AGENT')")
    public CustomerResponse updateCustomer(UUID customerId, CustomerRequestRecord request, UUID updatedByUserId) {
        UUID tenantId = TenantContextManager.getTenantId();

        CustomerEntity customer = customerRepository.findByIdAndTenantId(customerId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        customer.setFullName(request.fullName());
        customer.setEmail(request.email());
        customer.setPhoneNumber(request.phoneNumber());
        customer.setWhatsappNumber(request.whatsappNumber());
        customer.setAddress(request.address());

        CustomerEntity updatedCustomer = customerRepository.save(customer);

        logAudit(updatedByUserId, "CUSTOMER_UPDATED", "Customer updated: " + updatedCustomer.getFullName());

        return mapToResponse(updatedCustomer);
    }

    @Transactional(readOnly = true)
    public Page<CustomerResponse> getAllCustomers(Pageable pageable) {
        UUID tenantId = TenantContextManager.getTenantId();
        return customerRepository.findAllByTenantId(tenantId, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(UUID customerId) {
        UUID tenantId = TenantContextManager.getTenantId();
        CustomerEntity customer = customerRepository.findByIdAndTenantId(customerId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        return mapToResponse(customer);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public void deactivateCustomer(UUID customerId, UUID deactivatedByUserId) {
        UUID tenantId = TenantContextManager.getTenantId();

        CustomerEntity customer = customerRepository.findByIdAndTenantId(customerId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        customer.setIsActive(false);
        customerRepository.save(customer);

        logAudit(deactivatedByUserId, "CUSTOMER_DEACTIVATED", "Customer deactivated: " + customer.getFullName());
    }

    private CustomerResponse mapToResponse(CustomerEntity customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhoneNumber(),
                customer.getWhatsappNumber(),
                customer.getAddress(),
                customer.getIsActive(),
                customer.getCreatedAt(),
                customer.getUpdatedAt()
        );
    }

    private void logAudit(UUID userId, String action, String details) {
        UserEntity user = userId != null ? userRepository.findById(userId).orElse(null) : null;
        UUID tenantId = TenantContextManager.getTenantId();
        TenantEntity tenant = tenantId != null ? tenantRepository.findById(tenantId).orElse(null) : null;

        AuditLog log = AuditLog.builder()
                .user(user)
                .tenant(tenant)
                .action(action)
                .entityType("CUSTOMER")
                .details(details)
                .timestamp(LocalDateTime.now())
                .build();
        auditLogRepository.save(log);
    }
}
