package com.TripsManagement.TripsManagement.modules.trip;

import com.TripsManagement.TripsManagement.common.enums.TripStatusEnum;
import com.TripsManagement.TripsManagement.common.exceptions.ResourceNotFoundException;
import com.TripsManagement.TripsManagement.modules.audit.AuditLog;
import com.TripsManagement.TripsManagement.modules.audit.AuditLogRepository;
import com.TripsManagement.TripsManagement.modules.customer.CustomerEntity;
import com.TripsManagement.TripsManagement.modules.customer.CustomerRepository;
import com.TripsManagement.TripsManagement.modules.tenant.TenantContextManager;
import com.TripsManagement.TripsManagement.modules.user.UserEntity;
import com.TripsManagement.TripsManagement.modules.user.UserRepositoryInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TripService {

    private final TripRepository tripRepository;
    private final CustomerRepository customerRepository;
    private final UserRepositoryInterface userRepository;
    private final TripAssignmentRepository tripAssignmentRepository;
    private final AuditLogRepository auditLogRepository;

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'AGENT')")
    public TripResponseDto createTrip(CreateTripRequest request, Long createdByUserId) {
        Long tenantId = TenantContextManager.getTenantId();

        CustomerEntity customer = customerRepository.findByIdAndTenantId(request.customerId(), tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        UserEntity createdBy = userRepository.findByIdAndTenantId(createdByUserId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        TripEntity trip = TripEntity.builder()
                .customer(customer)
                .destination(request.destination())
                .departureDate(request.departureDate())
                .returnDate(request.returnDate())
                .loanAmount(request.loanAmount())
                .interestRate(request.interestRate())
                .totalAmount(calculateTotalAmount(request.loanAmount(), request.interestRate()))
                .status(TripStatusEnum.PENDING)
                .tenantId(tenantId)
                .createdBy(createdBy)
                .build();

        TripEntity savedTrip = tripRepository.save(trip);

        logAudit(createdByUserId, "TRIP_CREATED", "Trip created for customer: " + customer.getFullName());

        return mapToDto(savedTrip);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public TripResponseDto approveTrip(Long tripId, TripDecisionRequest request, Long approvedByUserId) {
        Long tenantId = TenantContextManager.getTenantId();

        TripEntity trip = tripRepository.findByIdAndTenantId(tripId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found"));

        if (trip.getStatus() != TripStatusEnum.PENDING) {
            throw new IllegalStateException("Only pending trips can be approved");
        }

        UserEntity approvedBy = userRepository.findByIdAndTenantId(approvedByUserId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        trip.setStatus(TripStatusEnum.APPROVED);
        trip.setApprovedBy(approvedBy);
        trip.setApprovedAt(LocalDateTime.now());
        trip.setNotes(request.notes());

        TripEntity savedTrip = tripRepository.save(trip);

        logAudit(approvedByUserId, "TRIP_APPROVED", "Trip approved: " + tripId);

        return mapToDto(savedTrip);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public TripResponseDto rejectTrip(Long tripId, TripDecisionRequest request, Long rejectedByUserId) {
        Long tenantId = TenantContextManager.getTenantId();

        TripEntity trip = tripRepository.findByIdAndTenantId(tripId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found"));

        if (trip.getStatus() != TripStatusEnum.PENDING) {
            throw new IllegalStateException("Only pending trips can be rejected");
        }

        trip.setStatus(TripStatusEnum.CANCELLED);
        trip.setNotes(request.notes());

        TripEntity savedTrip = tripRepository.save(trip);

        logAudit(rejectedByUserId, "TRIP_REJECTED", "Trip rejected: " + tripId);

        return mapToDto(savedTrip);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'AGENT')")
    public void assignUserToTrip(Long tripId, Long userId) {
        Long tenantId = TenantContextManager.getTenantId();

        TripEntity trip = tripRepository.findByIdAndTenantId(tripId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found"));

        UserEntity user = userRepository.findByIdAndTenantId(userId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        TripAssignment assignment = TripAssignment.builder()
                .trip(trip)
                .user(user)
                .assignedAt(LocalDateTime.now())
                .tenantId(tenantId)
                .build();

        tripAssignmentRepository.save(assignment);

        logAudit(userId, "TRIP_ASSIGNMENT", "User assigned to trip: " + tripId);
    }

    @Transactional(readOnly = true)
    public Page<TripResponseDto> getAllTrips(Pageable pageable) {
        Long tenantId = TenantContextManager.getTenantId();
        return tripRepository.findAllByTenantId(tenantId, pageable)
                .map(this::mapToDto);
    }

    @Transactional(readOnly = true)
    public TripResponseDto getTripById(Long tripId) {
        Long tenantId = TenantContextManager.getTenantId();
        TripEntity trip = tripRepository.findByIdAndTenantId(tripId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found"));
        return mapToDto(trip);
    }

    @Transactional(readOnly = true)
    public List<TripResponseDto> getTripsByStatus(TripStatusEnum status) {
        Long tenantId = TenantContextManager.getTenantId();
        return tripRepository.findByTenantIdAndStatus(tenantId, status)
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    private BigDecimal calculateTotalAmount(BigDecimal loanAmount, BigDecimal interestRate) {
        BigDecimal interest = loanAmount.multiply(interestRate).divide(BigDecimal.valueOf(100));
        return loanAmount.add(interest);
    }

    private TripResponseDto mapToDto(TripEntity trip) {
        return TripResponseDto.builder()
                .id(trip.getId())
                .customerId(trip.getCustomer().getId())
                .customerName(trip.getCustomer().getFullName())
                .destination(trip.getDestination())
                .departureDate(trip.getDepartureDate())
                .returnDate(trip.getReturnDate())
                .loanAmount(trip.getLoanAmount())
                .interestRate(trip.getInterestRate())
                .totalAmount(trip.getTotalAmount())
                .status(trip.getStatus())
                .createdById(trip.getCreatedBy().getId())
                .createdByName(trip.getCreatedBy().getFullName())
                .approvedById(trip.getApprovedBy() != null ? trip.getApprovedBy().getId() : null)
                .approvedByName(trip.getApprovedBy() != null ? trip.getApprovedBy().getFullName() : null)
                .approvedAt(trip.getApprovedAt())
                .notes(trip.getNotes())
                .createdAt(trip.getCreatedAt())
                .updatedAt(trip.getUpdatedAt())
                .build();
    }

    private void logAudit(Long userId, String action, String details) {
        AuditLog log = AuditLog.builder()
                .userId(userId)
                .action(action)
                .entityType("TRIP")
                .details(details)
                .timestamp(LocalDateTime.now())
                .tenantId(TenantContextManager.getTenantId())
                .build();
        auditLogRepository.save(log);
    }
}
