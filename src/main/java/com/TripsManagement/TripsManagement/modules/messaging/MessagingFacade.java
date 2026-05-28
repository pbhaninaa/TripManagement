package com.TripsManagement.TripsManagement.modules.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class MessagingFacade {

    private final MessagingService messagingService;

    public void sendLoanApproval(String phone, BigDecimal amount) {
        String msg = "Your loan of R" + amount + " has been approved.";
        messagingService.sendMessage(phone, msg);
    }

    public void sendPaymentReminder(String phone, BigDecimal balance) {
        String msg = "Reminder: Your balance is R" + balance;
        messagingService.sendMessage(phone, msg);
    }

    public void sendTripConfirmation(String phone, String destination) {
        String msg = "Trip to " + destination + " confirmed.";
        messagingService.sendMessage(phone, msg);
    }

    public void sendMessage(String phone, String message) {
        messagingService.sendMessage(phone, message);
    }
}