package com.TripsManagement.TripsManagement.modules.client;

import com.TripsManagement.TripsManagement.common.exceptions.ResourceNotFoundException;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantRepository;
import com.TripsManagement.TripsManagement.modules.notification.NotificationService;
import com.TripsManagement.TripsManagement.modules.notification.WhatsAppMessageRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;
    private final TenantRepository tenantRepository;
    private final NotificationService notificationService;

    /**
     * Register new client via API
     * **/
    @Transactional
    public ClientEntity registerClient(ClientEntity client) throws BusinessException {
        validatePhoneNumber(client.getPhoneNumber());
        if (clientRepository.existsByPhoneNumberAndTenantId(client.getPhoneNumber(), client.getTenant().getId())) {
            throw new BusinessException("Client with this phone number already exists");
        }
        TenantEntity tenant = tenantRepository.findById(client.getTenant().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));



        ClientEntity clientToSave = ClientEntity.builder()
                .tenant(tenant)
                .phoneNumber(client.getPhoneNumber())
                .name(client.getName())
                .email(generateEmailFromPhone(client.getPhoneNumber(), client.getTenant().getId()))
                .loanLimit(BigDecimal.ZERO)
                .currentLoanBalance(BigDecimal.ZERO)
                .monthlyLoanLimit(BigDecimal.ZERO)
                .availableForLifts(true)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        clientToSave = clientRepository.save(clientToSave);
        sendWelcomeMessage(clientToSave);
        return clientToSave;
    }


    /**
     * Register new client via WhatsApp
     */
    @Transactional
    public ClientEntity registerClientViaWhatsApp(UUID tenantId, String phoneNumber, String fullName)
            throws BusinessException, ResourceNotFoundException {

        TenantEntity tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        validatePhoneNumber(phoneNumber);

        if (clientRepository.existsByPhoneNumberAndTenantId(phoneNumber, tenantId)) {
            throw new BusinessException("Client with this phone number already exists");
        }

        ClientEntity client = ClientEntity.builder()
                .tenant(tenant)
                .phoneNumber(phoneNumber)
                .name(fullName)
                .email(generateEmailFromPhone(phoneNumber, tenantId))
                .loanLimit(BigDecimal.ZERO)
                .currentLoanBalance(BigDecimal.ZERO)
                .monthlyLoanLimit(BigDecimal.ZERO)
                .availableForLifts(true)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        client = clientRepository.save(client);
        sendWelcomeMessage(client);
        return client;
    }

    /**
     * Get client by phone number and tenant
     */
    public ClientEntity getClientByPhoneAndTenant(String phoneNumber, UUID tenantId)
            throws ResourceNotFoundException {
        return clientRepository.findByPhoneNumberAndTenantId(phoneNumber, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found"));
    }

    /**
     * Get client by ID with authorization check
     */
    public ClientEntity getClientById(UUID clientId, UUID tenantId)
            throws ResourceNotFoundException, BusinessException {
        ClientEntity client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found"));
        if (!client.getTenant().getId().equals(tenantId)) {
            throw new BusinessException("Unauthorized access to client");
        }
        return client;
    }

    /**
     * Get all clients for tenant
     */
    public List<ClientEntity> getClientsByTenant(UUID tenantId) {
        return clientRepository.findByTenantId(tenantId);
    }

    /**
     * Get available clients for lift service
     */
    public List<ClientEntity> getAvailableClientsForLifts(UUID tenantId) {
        return clientRepository.findByTenantIdAndAvailableForLiftsAndIsActive(tenantId, true, true);
    }

    /**
     * Set client credit limit
     */
    @Transactional
    public ClientEntity setCreditLimit(UUID clientId, UUID tenantId, BigDecimal limit)
            throws ResourceNotFoundException, BusinessException {
        ClientEntity client = getClientById(clientId, tenantId);
        if (limit == null || limit.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Credit limit must be greater than or equal to 0");
        }
        client.setLoanLimit(limit);
        client.setUpdatedAt(LocalDateTime.now());
        return clientRepository.save(client);
    }

    /**
     * Update client loan balance
     */
    @Transactional
    public void updateLoanBalance(UUID clientId, BigDecimal newBalance) throws ResourceNotFoundException {
        ClientEntity client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found"));
        client.setCurrentLoanBalance(newBalance);
        client.setUpdatedAt(LocalDateTime.now());
        clientRepository.save(client);
    }

    /**
     * Set monthly loan limit
     */
    @Transactional
    public ClientEntity setMonthlyLoanLimit(UUID clientId, UUID tenantId, BigDecimal monthlyLimit)
            throws ResourceNotFoundException, BusinessException {
        ClientEntity client = getClientById(clientId, tenantId);
        if (monthlyLimit == null || monthlyLimit.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Monthly loan limit must be greater than or equal to 0");
        }
        client.setMonthlyLoanLimit(monthlyLimit);
        client.setUpdatedAt(LocalDateTime.now());
        return clientRepository.save(client);
    }

    /**
     * Update client availability for lifts
     */
    @Transactional
    public ClientEntity setLiftAvailability(UUID clientId, UUID tenantId, boolean available)
            throws ResourceNotFoundException, BusinessException {
        ClientEntity client = getClientById(clientId, tenantId);
        client.setAvailableForLifts(available);
        client.setUpdatedAt(LocalDateTime.now());
        return clientRepository.save(client);
    }

    /**
     * Deactivate client account
     */
    @Transactional
    public ClientEntity deactivateClient(UUID clientId, UUID tenantId)
            throws ResourceNotFoundException, BusinessException {
        ClientEntity client = getClientById(clientId, tenantId);
        client.setIsActive(false);
        client.setUpdatedAt(LocalDateTime.now());
        return clientRepository.save(client);
    }

    public void sendWelcomeMessage(ClientEntity client) {
        try {
            String message = "Welcome to " + client.getTenant().getName() + "! 🎉\n\n" +
                    "Great to have you onboard. I am your WhatsApp assistant.\n\n" +
                    "You can reply with:\n" +
                    "1 - Confirm morning lift\n" +
                    "2 - Confirm evening lift\n" +
                    "3 - Confirm both lifts\n" +
                    "4 - No lift today\n" +
                    "5 - Loan options\n" +
                    "6 - Invoice and balance\n" +
                    "7 - Payment guide\n" +
                    "8 - Support contact\n" +
                    "0 - Main menu\n\n" +
                    "Type HELP anytime to see this menu again.";
            WhatsAppMessageRequest request = new WhatsAppMessageRequest(client.getPhoneNumber(), message);
            notificationService.sendWhatsAppNotification(client.getTenant().getId(), request);
        } catch (Exception e) {
            System.err.println("Failed to send welcome message: " + e.getMessage());
        }
    }

    private void validatePhoneNumber(String phoneNumber) throws BusinessException {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            throw new BusinessException("Phone number cannot be empty");
        }
        if (!phoneNumber.matches("^\\+?[0-9]{10,15}$")) {
            throw new BusinessException("Invalid phone number format");
        }
    }

    private String generateEmailFromPhone(String phoneNumber, UUID tenantId) {
        String sanitized = phoneNumber.replaceAll("[^0-9]", "");
        return "client-" + sanitized + "-" + tenantId.toString().substring(0, 8) + "@platform.local";
    }

    public List<ClientEntity> getAll() {
        return clientRepository.findAll();
    }
}