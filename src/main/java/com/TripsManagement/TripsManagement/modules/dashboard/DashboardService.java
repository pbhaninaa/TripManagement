package com.TripsManagement.TripsManagement.modules.dashboard;

import com.TripsManagement.TripsManagement.common.enums.TripStatusEnum;
import com.TripsManagement.TripsManagement.common.exceptions.ResourceNotFoundException;
import com.TripsManagement.TripsManagement.modules.customer.CustomerEntity;
import com.TripsManagement.TripsManagement.modules.customer.CustomerRepository;
import com.TripsManagement.TripsManagement.modules.tenant.TenantRepository;
import com.TripsManagement.TripsManagement.modules.trip.TripRepository;
import com.TripsManagement.TripsManagement.modules.user.UserRepositoryInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final TenantRepository tenantRepository;
    private final UserRepositoryInterface userRepository;
    private final CustomerRepository customerRepository;
    private final TripRepository tripRepository;

    public PlatformDashboardDto getPlatformDashboard() {
        long totalTenants = tenantRepository.count();
        long activeTenants = tenantRepository.countByIsActiveTrue();
        long totalUsers = userRepository.count();
        long totalCustomers = customerRepository.count();
        long totalTrips = tripRepository.count();

        Map<String, Long> tripsByStatus = new HashMap<>();
        for (TripStatusEnum status : TripStatusEnum.values()) {
            tripsByStatus.put(status.name(), tripRepository.countByStatus(status));
        }

        // Calculate total loan amount
        BigDecimal totalLoanAmount = tripRepository.sumTotalLoanAmount();
        if (totalLoanAmount == null) {
            totalLoanAmount = BigDecimal.ZERO;
        }

        return new PlatformDashboardDto(
                totalTenants,
                activeTenants,
                totalUsers,
                totalCustomers,
                totalTrips,
                tripsByStatus,
                totalLoanAmount
        );
    }

    public TenantDashboardDto getTenantDashboard(UUID tenantId) {
        long totalUsers = userRepository.countByTenantId(tenantId);
        long totalCustomers = customerRepository.countByTenantId(tenantId);
        long activeCustomers = customerRepository.countByTenantIdAndIsActiveTrue(tenantId);
        long totalTrips = tripRepository.countByCustomer_Tenant_Id(tenantId);

        Map<String, Long> tripsByStatus = new HashMap<>();
        for (TripStatusEnum status : TripStatusEnum.values()) {
            tripsByStatus.put(status.name(), tripRepository.countByCustomer_Tenant_IdAndStatus(tenantId, status));
        }

        BigDecimal totalLoanAmount = tripRepository.sumTotalLoanAmountByTenantId(tenantId);
        if (totalLoanAmount == null) {
            totalLoanAmount = BigDecimal.ZERO;
        }

        BigDecimal pendingLoanAmount = tripRepository.sumLoanAmountByTenantIdAndStatus(
                tenantId, TripStatusEnum.PENDING);
        if (pendingLoanAmount == null) {
            pendingLoanAmount = BigDecimal.ZERO;
        }

        return new TenantDashboardDto(
                totalUsers,
                totalCustomers,
                activeCustomers,
                totalTrips,
                tripsByStatus,
                totalLoanAmount,
                pendingLoanAmount
        );
    }

    public CustomerDashboardDto getCustomerDashboard(UUID customerId, UUID tenantId) {
        CustomerEntity customer = customerRepository.findByIdAndTenantId(customerId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        long totalTrips = tripRepository.countByCustomerId(customerId);
        long pendingTrips = tripRepository.countByCustomerIdAndStatus(customerId, TripStatusEnum.PENDING);
        long approvedTrips = tripRepository.countByCustomerIdAndStatus(customerId, TripStatusEnum.APPROVED);
        long completedTrips = tripRepository.countByCustomerIdAndStatus(customerId, TripStatusEnum.COMPLETED);

        BigDecimal totalLoanAmount = tripRepository.sumLoanAmountByCustomerId(customerId);
        if (totalLoanAmount == null) {
            totalLoanAmount = BigDecimal.ZERO;
        }

        BigDecimal activeLoanAmount = tripRepository.sumActiveLoanAmountByCustomerId(customerId);
        if (activeLoanAmount == null) {
            activeLoanAmount = BigDecimal.ZERO;
        }

        return new CustomerDashboardDto(
                customer.getId(),
                customer.getFullName(),
                customer.getEmail(),
                customer.getPhoneNumber(),
                totalTrips,
                pendingTrips,
                approvedTrips,
                completedTrips,
                totalLoanAmount,
                activeLoanAmount
        );
    }
}
