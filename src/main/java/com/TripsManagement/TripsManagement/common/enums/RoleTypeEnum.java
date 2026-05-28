package com.TripsManagement.TripsManagement.common.enums;

public enum RoleTypeEnum {
    PLATFORM_ADMIN,  // Super admin - manages entire platform
    TENANT_ADMIN,    // Tenant owner - manages their organization
    TENANT_MANAGER,  // Tenant manager - manages operations
    TENANT_AGENT,    // Tenant agent - handles day-to-day tasks
    CLIENT           // End customer
}
