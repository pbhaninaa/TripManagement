package com.TripsManagement.TripsManagement.modules.whatsapp;

import com.TripsManagement.TripsManagement.common.exceptions.ResourceNotFoundException;
import com.TripsManagement.TripsManagement.modules.client.BusinessException;
import com.TripsManagement.TripsManagement.modules.client.ClientEntity;
import com.TripsManagement.TripsManagement.modules.client.ClientService;
import com.TripsManagement.TripsManagement.modules.loan.LoanEntity;
import com.TripsManagement.TripsManagement.modules.loan.LoanRepository;
import com.TripsManagement.TripsManagement.modules.loan.LoanService;
import com.TripsManagement.TripsManagement.modules.notification.NotificationService;
import com.TripsManagement.TripsManagement.modules.notification.WhatsAppMessageRequest;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WhatsAppChatbotService {

    private final WhatsAppInteractionRepository interactionRepository;
    private final ClientService clientService;
    private final LoanService loanService;
    private final TenantRepository tenantRepository;
    private final LoanRepository loanRepository;
    private final NotificationService notificationService;

    /**
     * Process inbound WhatsApp message
     */
    @Transactional
    public void handleInboundMessage(UUID tenantId, String fromPhoneNumber, String messageText)
            throws ResourceNotFoundException, BusinessException {

        TenantEntity tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        // Find or create client
        ClientEntity client;
        try {
            client = clientService.getClientByPhoneAndTenant(fromPhoneNumber, tenantId);
        } catch (ResourceNotFoundException e) {
            // Auto-register new client
            client = clientService.registerClientViaWhatsApp(tenantId, fromPhoneNumber, "Client-" + fromPhoneNumber);
        }

        // Record interaction
        recordInteraction(tenant, client, messageText, WhatsAppInteractionEntity.MessageDirection.INBOUND);

        // Route message
        String response = routeMessage(client, messageText, tenant);

        // Send response
        sendResponse(tenant, client, response);

        // Record response interaction
        recordInteraction(tenant, client, response, WhatsAppInteractionEntity.MessageDirection.OUTBOUND);
    }

    /**
     * Route message to appropriate handler
     */
    private String routeMessage(ClientEntity client, String message, TenantEntity tenant) throws BusinessException {
        String command = message.trim().toUpperCase();

        if (command.equals("HELP")) {
            return getHelpMessage(tenant);
        } else if (command.startsWith("LOAN ")) {
            return handleLoanRequest(client, message, tenant);
        } else if (command.startsWith("CONFIRM ") || command.equals("YES")) {
            return handleLiftConfirmation(client, "YES");
        } else if (command.equals("NO")) {
            return handleLiftConfirmation(client, "NO");
        } else if (command.startsWith("BALANCE")) {
            return getAccountBalance(client);
        } else if (command.startsWith("LOAN STATUS")) {
            return getLoanStatus(client);
        } else {
            return "I didn't understand that. Type 'HELP' for available commands.";
        }
    }

    /**
     * Handle loan request: "LOAN 5000"
     */
    private String handleLoanRequest(ClientEntity client, String message, TenantEntity tenant)
            throws BusinessException {

        try {
            String amount = message.substring(5).trim();
            BigDecimal requestedAmount = new BigDecimal(amount);

            LoanEntity loan = loanService.processLoanRequest(client, requestedAmount);

            return "📋 *Loan Request Received*\n" +
                    "Amount: " + requestedAmount + "\n" +
                    "Status: PENDING\n" +
                    "Interest Rate: " + loan.getInterestRate() + "%\n" +
                    "Monthly Installment: " + loan.getMonthlyInstallment() + "\n\n" +
                    "Your request is being reviewed. You'll be notified shortly.";
        } catch (NumberFormatException e) {
            return "Invalid amount. Usage: LOAN 5000";
        } catch (BusinessException e) {
            return "❌ Loan Request Failed\n" + e.getMessage();
        }
    }

    /**
     * Handle lift confirmation
     */
    private String handleLiftConfirmation(ClientEntity client, String response) {
        boolean confirmed = response.equalsIgnoreCase("YES");

        return confirmed
                ? "✅ You're confirmed for pickup! Driver will arrive soon."
                : "✅ Noted. No pickup scheduled for today.";
    }

    /**
     * Get account balance
     */
    private String getAccountBalance(ClientEntity client) {
        return "💰 *Your Account*\n" +
                "Credit Limit: " + client.getLoanLimit() + "\n" +
                "Current Balance: " + client.getCurrentLoanBalance() + "\n" +
                "Available: " + client.getLoanLimit().subtract(client.getCurrentLoanBalance()) + "\n" +
                "Status: " + (client.getIsActive() ? "ACTIVE" : "INACTIVE");
    }

    /**
     * Get loan status
     */
    private String getLoanStatus(ClientEntity client) {
        var loans = loanRepository.findByClientId(client.getId());

        if (loans.isEmpty()) {
            return "You have no active loans.";
        }

        StringBuilder status = new StringBuilder("📊 *Your Loans*\n\n");
        for (LoanEntity loan : loans) {
            status.append("Loan #").append(loan.getId().toString().substring(0, 8)).append("\n")
                    .append("Principal: ").append(loan.getPrincipalAmount()).append("\n")
                    .append("Status: ").append(loan.getStatus()).append("\n")
                    .append("Outstanding: ").append(loan.getOutstandingBalance()).append("\n\n");
        }

        return status.toString();
    }

    /**
     * Get help message
     */
    private String getHelpMessage(TenantEntity tenant) {
        return "📖 *Available Commands*\n\n" +
                "*LOAN [amount]* - Request a loan\n" +
                "Example: LOAN 5000\n\n" +
                "*YES/NO* - Confirm/decline pickup\n\n" +
                "*BALANCE* - Check account balance\n\n" +
                "*LOAN STATUS* - View your loans\n\n" +
                "*HELP* - Show this menu\n\n" +
                "Questions? Contact " + tenant.getName();
    }

    /**
     * Record WhatsApp interaction
     */
    @Transactional
    protected void recordInteraction(TenantEntity tenant, ClientEntity client, String message,
                                     WhatsAppInteractionEntity.MessageDirection direction) {
        WhatsAppInteractionEntity interaction = WhatsAppInteractionEntity.builder()
                .tenant(tenant)
                .client(client)
                .interactionType(WhatsAppInteractionEntity.InteractionType.LOAN_REQUEST)
                .messageDirection(direction)
                .message(message)
                .status(WhatsAppInteractionEntity.InteractionStatus.PROCESSED)
                .build();

        interactionRepository.save(interaction);
    }

    /**
     * Send response via WhatsApp
     */
    private void sendResponse(TenantEntity tenant, ClientEntity client, String response) {
        try {
            WhatsAppMessageRequest request = new WhatsAppMessageRequest(client.getPhoneNumber(), response);
            notificationService.sendWhatsAppNotification(tenant.getId(), request);
        } catch (Exception e) {
            System.err.println("Failed to send WhatsApp response: " + e.getMessage());
        }
    }
}
