package com.TripsManagement.TripsManagement.modules.whatsapp;

import com.TripsManagement.TripsManagement.modules.client.ClientEntity;
import com.TripsManagement.TripsManagement.modules.client.ClientRepository;
import com.TripsManagement.TripsManagement.modules.client.ClientService;
import com.TripsManagement.TripsManagement.modules.loan.LoanEntity;
import com.TripsManagement.TripsManagement.modules.loan.LoanService;
import com.TripsManagement.TripsManagement.modules.lift.DailyLiftConfirmationService;
import com.TripsManagement.TripsManagement.modules.route.Route;
import com.TripsManagement.TripsManagement.modules.route.RouteRepository;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantRepository;
import com.TripsManagement.TripsManagement.security.TwilioWebhookSignatureValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/whatsapp/webhook")
@RequiredArgsConstructor
@Slf4j
public class WhatsAppWebhookController {

    private final DailyLiftConfirmationService confirmationService;
    private final ClientRepository clientRepository;
    private final RouteRepository routeRepository;
    private final WhatsAppService whatsAppService;
    private final TenantRepository tenantRepository;
    private final LoanService loanService;
    private final ClientService clientService;
    private final TwilioWebhookSignatureValidator webhookSignatureValidator;

    /**
     * Handle incoming WhatsApp messages from Twilio
     */
    @PostMapping
    public ResponseEntity<String> handleIncomingMessage(
            @RequestHeader(value = "X-Twilio-Signature", required = false) String twilioSignature,
            @RequestParam Map<String, String> payload
    ) {
        if (!webhookSignatureValidator.isValid(twilioSignature, payload)) {
            log.warn("Rejected WhatsApp webhook with invalid Twilio signature");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Invalid signature");
        }

        try {
            String messageSid = payload.get("MessageSid");
            String from = payload.get("From"); // whatsapp:+1234567890
            String body = payload.get("Body"); // Message content
            log.info("Received WhatsApp message sid={} from {}: {}", messageSid, from, body);

            if (from == null || from.isBlank() || body == null || body.isBlank()) {
                log.warn("Invalid WhatsApp payload, missing From or Body");
                return ResponseEntity.badRequest().body("Invalid payload");
            }

            // Extract phone number (remove "whatsapp:" prefix)
            String phoneNumber = normalizePhoneNumber(from);

            // Find client by phone number
            ClientEntity client = clientRepository.findByPhoneNumber(phoneNumber);
            if (client == null && !phoneNumber.startsWith("+")) {
                client = clientRepository.findByPhoneNumber("+" + phoneNumber);
            }
            if (client == null && phoneNumber.startsWith("+")) {
                client = clientRepository.findByPhoneNumber(phoneNumber.substring(1));
            }

            if (client == null) {
                client = autoRegisterClient(phoneNumber);
                if (client == null) {
                    log.warn("Client not found and auto-registration failed for phone number: {}", phoneNumber);
                    return ResponseEntity.ok("Client not found");
                }
            }

            // Find client's active route
            TenantEntity tenant = tenantRepository.findById(client.getTenant().getId())
                    .orElse(null);
            if (tenant == null) {
                log.warn("Tenant not found for client: {}", client.getId());
                return ResponseEntity.ok("Tenant not found");
            }

            if (messageSid != null && !messageSid.isBlank()
                    && whatsAppService.hasProcessedInboundMessage(tenant.getId(), messageSid)) {
                log.info("Skipping duplicate inbound message sid={} for tenant={}", messageSid, tenant.getId());
                return ResponseEntity.ok("Already processed");
            }

            // Process client response
            processClientResponse(client, body.trim(), tenant.getId(), messageSid);

            return ResponseEntity.ok("Message processed");
        } catch (Exception e) {
            log.error("Error processing WhatsApp webhook", e);
            return ResponseEntity.internalServerError().body("Error processing message");
        }
    }

    /**
     * Process client's response to lift confirmation
     */
    private void processClientResponse(
            ClientEntity client,
            String response,
            UUID tenantId,
            String messageSid
    ) {
        String normalized = response.trim().toUpperCase();
        if (tryHandlePendingState(client, normalized)) {
            return;
        }
        switch (normalized) {
            case "1":
                // Morning lift only
                Route routeForMorning = getClientRoute(client, tenantId);
                if (routeForMorning == null) {
                    return;
                }
                confirmationService.confirmMorningLift(client.getId(), routeForMorning.getId());
                whatsAppService.sendConfirmationReceipt(client, true, false);
                whatsAppService.recordInboundInteraction(
                        tenantId,
                        client,
                        messageSid,
                        response,
                        WhatsAppInteractionEntity.InteractionStatus.PROCESSED
                );
                log.info("Morning lift confirmed for client {}", client.getId());
                break;

            case "2":
                // Afternoon lift only
                Route routeForAfternoon = getClientRoute(client, tenantId);
                if (routeForAfternoon == null) {
                    return;
                }
                confirmationService.confirmAfternoonLift(client.getId(), routeForAfternoon.getId());
                whatsAppService.sendConfirmationReceipt(client, false, true);
                whatsAppService.recordInboundInteraction(
                        tenantId,
                        client,
                        messageSid,
                        response,
                        WhatsAppInteractionEntity.InteractionStatus.PROCESSED
                );
                log.info("Afternoon lift confirmed for client {}", client.getId());
                break;

            case "3":
                // Both morning and afternoon
                Route routeForBoth = getClientRoute(client, tenantId);
                if (routeForBoth == null) {
                    return;
                }
                confirmationService.confirmMorningLift(client.getId(), routeForBoth.getId());
                confirmationService.confirmAfternoonLift(client.getId(), routeForBoth.getId());
                whatsAppService.sendConfirmationReceipt(client, true, true);
                whatsAppService.recordInboundInteraction(
                        tenantId,
                        client,
                        messageSid,
                        response,
                        WhatsAppInteractionEntity.InteractionStatus.PROCESSED
                );
                log.info("Both lifts confirmed for client {}", client.getId());
                break;

            case "4":
                // No lift needed
                Route routeForCancel = getClientRoute(client, tenantId);
                if (routeForCancel == null) {
                    return;
                }
                confirmationService.cancelMorningLift(client.getId(), routeForCancel.getId(), "Client declined");
                confirmationService.cancelAfternoonLift(client.getId(), routeForCancel.getId(), "Client declined");
                whatsAppService.sendCancellationConfirmation(client, "today's");
                whatsAppService.recordInboundInteraction(
                        tenantId,
                        client,
                        messageSid,
                        response,
                        WhatsAppInteractionEntity.InteractionStatus.PROCESSED
                );
                log.info("Lifts cancelled for client {}", client.getId());
                break;

            case "LOAN":
            case "LOANS":
            case "5":
                whatsAppService.sendTextMessage(
                        client,
                        "Loan menu:\n" +
                                "- Reply with loan amount only (example: 5000)\n" +
                                "- Reply LIMIT to check available limit\n" +
                                "- Reply LOAN STATUS to check your latest loan\n" +
                                "- Reply CANCEL to exit loan flow\n" +
                                "- Reply 0 for main menu"
                );
                whatsAppService.setPendingConversationState(
                        client,
                        WhatsAppInteractionEntity.InteractionType.LOAN_REQUEST,
                        "LOAN_AWAITING_AMOUNT"
                );
                break;

            case "CANCEL":
                whatsAppService.clearPendingConversationState(client);
                whatsAppService.sendTextMessage(client, "Cancelled current flow. Reply 0 for main menu.");
                break;

            case "LIMIT":
                BigDecimal available = client.getLoanLimit().subtract(client.getCurrentLoanBalance());
                whatsAppService.sendTextMessage(
                        client,
                        "Your loan limit summary:\n" +
                                "Total limit: " + client.getLoanLimit() + "\n" +
                                "Used: " + client.getCurrentLoanBalance() + "\n" +
                                "Available: " + available
                );
                break;

            case "LOAN STATUS":
            case "STATUS":
                List<LoanEntity> loans = loanService.getClientLoans(client.getId());
                if (loans.isEmpty()) {
                    whatsAppService.sendTextMessage(client, "You currently have no loan record.");
                } else {
                    LoanEntity latest = loans.get(loans.size() - 1);
                    whatsAppService.sendTextMessage(
                            client,
                            "Latest loan status:\n" +
                                    "Status: " + latest.getStatus() + "\n" +
                                    "Principal: " + latest.getPrincipalAmount() + "\n" +
                                    "Outstanding: " + latest.getOutstandingBalance()
                    );
                }
                break;

            case "INVOICE":
            case "INVOICES":
            case "6":
                whatsAppService.sendTextMessage(
                        client,
                        "Invoice menu:\n" +
                                "1 - Monthly invoice summary\n" +
                                "2 - Outstanding balance\n" +
                                "3 - Start payment flow\n" +
                                "- Reply 0 for main menu."
                );
                whatsAppService.setPendingConversationState(
                        client,
                        WhatsAppInteractionEntity.InteractionType.INVOICE_DELIVERY,
                        "INVOICE_AWAITING_CHOICE"
                );
                break;

            case "PAY":
            case "PAYMENT":
            case "7":
                whatsAppService.sendTextMessage(
                        client,
                        "Payment flow:\n" +
                                "Please reply with payment amount only.\n" +
                                "Example: 500\n" +
                                "Type CANCEL to stop."
                );
                whatsAppService.setPendingConversationState(
                        client,
                        WhatsAppInteractionEntity.InteractionType.PAYMENT_REMINDER,
                        "PAY_AWAITING_AMOUNT"
                );
                break;

            case "SUPPORT":
            case "8":
                whatsAppService.sendTextMessage(
                        client,
                        "Support contact:\n" +
                                "- Reply with your issue in one message.\n" +
                                "- Our team will follow up during business hours.\n" +
                                "- Reply 0 for main menu."
                );
                break;

            case "BALANCE":
                BigDecimal balance = client.getCurrentLoanBalance();
                whatsAppService.sendTextMessage(
                        client,
                        "Account balance summary:\n" +
                                "Current loan balance: " + balance + "\n" +
                                "For invoice details, reply INVOICE."
                );
                break;

            case "0":
            case "HELP":
            case "MENU":
            case "START":
            case "HI":
            case "HELLO":
                whatsAppService.clearPendingConversationState(client);
                whatsAppService.sendTextMessage(
                        client,
                        "Main menu:\n" +
                                "1 - Morning lift\n" +
                                "2 - Evening lift\n" +
                                "3 - Both lifts\n" +
                                "4 - No lift today\n" +
                                "5 - Loan options\n" +
                                "6 - Invoice and balance\n" +
                                "7 - Payment guide\n" +
                                "8 - Support"
                );
                break;

            default:
                if (normalized.startsWith("APPLY ")) {
                    handleLoanApplication(client, normalized);
                    break;
                }

                if (normalized.startsWith("LOAN ")) {
                    handleLoanApplication(client, "APPLY " + normalized.substring(5).trim());
                    break;
                }

                whatsAppService.recordInboundInteraction(
                        tenantId,
                        client,
                        messageSid,
                        response,
                        WhatsAppInteractionEntity.InteractionStatus.RESPONDED
                );
                whatsAppService.sendTextMessage(
                        client,
                        "Sorry, I did not understand that.\n" +
                                "Reply HELP to see available options."
                );
                log.warn("Unknown response from client {}: {}", client.getId(), response);
                break;
        }
    }

    private boolean tryHandlePendingState(ClientEntity client, String normalized) {
        var pendingStateOpt = whatsAppService.getPendingConversationState(client);
        if (pendingStateOpt.isEmpty()) {
            return false;
        }

        String state = pendingStateOpt.get();

        if ("CANCEL".equals(normalized) || "0".equals(normalized) || "HELP".equals(normalized)) {
            whatsAppService.clearPendingConversationState(client);
            return false;
        }

        if ("LOAN_AWAITING_AMOUNT".equals(state)) {
            if (normalized.matches("^\\d+(\\.\\d+)?$")) {
                handleLoanApplication(client, "APPLY " + normalized);
                return true;
            }

            if (!normalized.startsWith("APPLY ")) {
                whatsAppService.sendTextMessage(
                        client,
                        "Please provide only the loan amount (example: 5000), or type CANCEL."
                );
                return true;
            }

            return false;
        }

        if ("INVOICE_AWAITING_CHOICE".equals(state)) {
            switch (normalized) {
                case "1":
                case "SUMMARY":
                    whatsAppService.clearPendingConversationState(client);
                    whatsAppService.sendTextMessage(
                            client,
                            "Monthly invoice summary:\n" +
                                    "Invoices are generated and sent automatically at month end.\n" +
                                    "Reply INVOICE anytime to reopen invoice menu."
                    );
                    return true;
                case "2":
                case "BALANCE":
                    whatsAppService.clearPendingConversationState(client);
                    BigDecimal balance = client.getCurrentLoanBalance();
                    whatsAppService.sendTextMessage(
                            client,
                            "Outstanding balance: " + balance + "\n" +
                                    "Reply INVOICE to see more options."
                    );
                    return true;
                case "3":
                case "PAY":
                case "PAYMENT":
                    whatsAppService.sendTextMessage(
                            client,
                            "Payment flow:\nPlease reply with payment amount only.\nExample: 500"
                    );
                    whatsAppService.setPendingConversationState(
                            client,
                            WhatsAppInteractionEntity.InteractionType.PAYMENT_REMINDER,
                            "PAY_AWAITING_AMOUNT"
                    );
                    return true;
                default:
                    whatsAppService.sendTextMessage(
                            client,
                            "Please choose 1, 2 or 3 from the invoice menu, or type CANCEL."
                    );
                    return true;
            }
        }

        if ("PAY_AWAITING_AMOUNT".equals(state)) {
            if (!normalized.matches("^\\d+(\\.\\d+)?$")) {
                whatsAppService.sendTextMessage(client, "Invalid amount. Reply with amount only, e.g. 500.");
                return true;
            }

            whatsAppService.sendTextMessage(client, "Got it. Now reply with payment reference code.");
            whatsAppService.setPendingConversationState(
                    client,
                    WhatsAppInteractionEntity.InteractionType.PAYMENT_REMINDER,
                    "PAY_AWAITING_REFERENCE:" + normalized
            );
            return true;
        }

        if (state.startsWith("PAY_AWAITING_REFERENCE:")) {
            String amount = state.substring("PAY_AWAITING_REFERENCE:".length());
            whatsAppService.clearPendingConversationState(client);
            whatsAppService.sendTextMessage(
                    client,
                    "Payment intent received ✅\n" +
                            "Amount: " + amount + "\n" +
                            "Reference: " + normalized + "\n\n" +
                            "We are verifying this payment in the background."
            );
            return true;
        }

        return false;
    }

    private Route getClientRoute(ClientEntity client, UUID tenantId) {
        List<Route> routes = routeRepository.findByTenantIdAndActiveTrue(tenantId);
        if (routes.isEmpty()) {
            whatsAppService.sendTextMessage(
                    client,
                    "No active lift route is configured for your tenant yet. Please contact support."
            );
            log.warn("No active routes found for tenant {}", tenantId);
            return null;
        }
        return routes.get(0);
    }

    private ClientEntity autoRegisterClient(String phoneNumber) {
        try {
            List<TenantEntity> activeTenants = tenantRepository.findAll()
                    .stream()
                    .filter(TenantEntity::getIsActive)
                    .toList();

            if (activeTenants.isEmpty()) {
                return null;
            }

            // Use first active tenant for sandbox/demo auto-onboarding.
            TenantEntity tenant = activeTenants.get(0);
            String defaultName = "Client-" + phoneNumber.replaceAll("[^0-9]", "");
            ClientEntity client = clientService.registerClientViaWhatsApp(
                    tenant.getId(),
                    phoneNumber,
                    defaultName
            );

            whatsAppService.sendTextMessage(
                    client,
                    "Welcome! ✅ Your number is now registered.\n" +
                            "Reply HELP to open the interactive menu."
            );
            return client;
        } catch (Exception e) {
            log.error("Failed to auto-register client for phone {}", phoneNumber, e);
            return null;
        }
    }

    private void handleLoanApplication(ClientEntity client, String command) {
        String amountText = command.substring("APPLY ".length()).trim();
        try {
            BigDecimal amount = new BigDecimal(amountText);
            LoanEntity loan = loanService.processLoanRequest(client, amount);
            whatsAppService.clearPendingConversationState(client);
            whatsAppService.sendTextMessage(
                    client,
                    "Loan request received ✅\n" +
                            "Amount: " + loan.getPrincipalAmount() + "\n" +
                            "Status: " + loan.getStatus() + "\n" +
                            "Monthly installment: " + loan.getMonthlyInstallment() + "\n\n" +
                            "We are now validating and processing in the background."
            );
        } catch (Exception e) {
            whatsAppService.sendTextMessage(
                    client,
                    "Loan request failed: " + e.getMessage() + "\n" +
                            "Try format: APPLY 5000 or type CANCEL."
            );
        }
    }

    /**
     * Webhook verification endpoint for Twilio
     */
    @GetMapping
    public ResponseEntity<String> verifyWebhook(@RequestParam(required = false) String hub_challenge) {
        // Return the challenge token for webhook verification
        if (hub_challenge != null) {
            return ResponseEntity.ok(hub_challenge);
        }
        return ResponseEntity.ok("WhatsApp webhook is active");
    }

    private String normalizePhoneNumber(String rawValue) {
        return rawValue.replace("whatsapp:", "").trim();
    }
}
