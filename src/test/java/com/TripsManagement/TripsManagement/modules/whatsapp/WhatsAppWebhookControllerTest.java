package com.TripsManagement.TripsManagement.modules.whatsapp;

import com.TripsManagement.TripsManagement.modules.client.ClientEntity;
import com.TripsManagement.TripsManagement.modules.client.ClientRepository;
import com.TripsManagement.TripsManagement.modules.client.ClientService;
import com.TripsManagement.TripsManagement.modules.lift.DailyLiftConfirmationService;
import com.TripsManagement.TripsManagement.modules.loan.LoanService;
import com.TripsManagement.TripsManagement.security.TwilioWebhookSignatureValidator;
import com.TripsManagement.TripsManagement.modules.route.Route;
import com.TripsManagement.TripsManagement.modules.route.RouteRepository;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WhatsAppWebhookControllerTest {

    @Mock
    private DailyLiftConfirmationService confirmationService;
    @Mock
    private ClientRepository clientRepository;
    @Mock
    private RouteRepository routeRepository;
    @Mock
    private WhatsAppService whatsAppService;
    @Mock
    private TenantRepository tenantRepository;
    @Mock
    private LoanService loanService;
    @Mock
    private ClientService clientService;
    @Mock
    private TwilioWebhookSignatureValidator webhookSignatureValidator;

    @InjectMocks
    private WhatsAppWebhookController controller;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        when(webhookSignatureValidator.isValid(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any()))
                .thenReturn(true);
    }

    @Test
    void shouldRejectPayloadWhenBodyMissing() {
        ResponseEntity<String> response = controller.handleIncomingMessage(
                null,
                Map.of("From", "whatsapp:+27782141216", "MessageSid", "SM-1")
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid payload", response.getBody());
    }

    @Test
    void shouldReturnClientNotFoundWhenNoClientMatchesNumber() {
        when(clientRepository.findByPhoneNumber("+27782141216")).thenReturn(null);

        ResponseEntity<String> response = controller.handleIncomingMessage(
                null,
                Map.of("From", "whatsapp:+27782141216", "Body", "1", "MessageSid", "SM-2")
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Client not found", response.getBody());
    }

    @Test
    void shouldSkipDuplicateMessageSid() {
        UUID tenantId = UUID.randomUUID();

        TenantEntity tenant = TenantEntity.builder().name("Tenant").code("TN").build();
        tenant.setId(tenantId);

        ClientEntity client = ClientEntity.builder().name("Client").phoneNumber("+27782141216").tenant(tenant).build();

        when(clientRepository.findByPhoneNumber("+27782141216")).thenReturn(client);
        when(tenantRepository.findById(tenantId)).thenReturn(Optional.of(tenant));
        when(whatsAppService.hasProcessedInboundMessage(tenantId, "SM-3")).thenReturn(true);

        ResponseEntity<String> response = controller.handleIncomingMessage(
                null,
                Map.of("From", "whatsapp:+27782141216", "Body", "1", "MessageSid", "SM-3")
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Already processed", response.getBody());
        verify(routeRepository, never()).findByTenantIdAndActiveTrue(any());
    }

    @Test
    void shouldProcessValidMessageWhenClientAndRouteExist() {
        UUID tenantId = UUID.randomUUID();
        UUID routeId = UUID.randomUUID();

        TenantEntity tenant = TenantEntity.builder().name("Tenant").code("TN").build();
        tenant.setId(tenantId);

        ClientEntity client = ClientEntity.builder().name("Client").phoneNumber("+27782141216").tenant(tenant).build();
        client.setId(UUID.randomUUID());

        Route route = new Route();
        route.setId(routeId);

        when(clientRepository.findByPhoneNumber("+27782141216")).thenReturn(client);
        when(tenantRepository.findById(tenantId)).thenReturn(Optional.of(tenant));
        when(whatsAppService.hasProcessedInboundMessage(tenantId, "SM-4")).thenReturn(false);
        when(routeRepository.findByTenantIdAndActiveTrue(tenantId)).thenReturn(List.of(route));

        ResponseEntity<String> response = controller.handleIncomingMessage(
                null,
                Map.of("From", "whatsapp:+27782141216", "Body", "1", "MessageSid", "SM-4")
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Message processed", response.getBody());
        verify(confirmationService).confirmMorningLift(eq(client.getId()), eq(routeId));
    }
}

