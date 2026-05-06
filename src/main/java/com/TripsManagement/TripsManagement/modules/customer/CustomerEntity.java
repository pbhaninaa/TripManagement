package com.TripsManagement.TripsManagement.modules.customer;

import com.TripsManagement.TripsManagement.common.BaseEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "customers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private TenantEntity tenant;

    @Column(nullable = false, length = 200, name = "full_name")
    private String fullName;

    @Column(length = 150)
    private String email;

    @Column(length = 30, name = "phone_number")
    private String phoneNumber;

    @Column(length = 30, name = "whatsapp_number")
    private String whatsappNumber;

    @Column(length = 500)
    private String address;

    @Column(nullable = false, name = "is_active")
    private Boolean isActive = true;

    @Column(name = "tenant_id", insertable = false, updatable = false)
    private Long tenantId;
}
