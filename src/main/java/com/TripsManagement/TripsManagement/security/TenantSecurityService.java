package com.TripsManagement.TripsManagement.security;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service("tenantSecurityService")
public class TenantSecurityService {

    public boolean isSameTenant(UUID tenantId, UUID userTenantId) {
        if (tenantId == null || userTenantId == null) {
            return false;
        }
        return tenantId.equals(userTenantId);
    }

    public boolean canAccessCustomer(UUID customerTenantId, UUID userTenantId) {
        if (customerTenantId == null || userTenantId == null) {
            return false;
        }
        return customerTenantId.equals(userTenantId);
    }
}
