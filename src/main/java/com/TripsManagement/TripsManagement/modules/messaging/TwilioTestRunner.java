package com.TripsManagement.TripsManagement.modules.messaging;


import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class TwilioTestRunner implements CommandLineRunner {

    private final TwilioWhatsAppService twilioWhatsAppService;

    public TwilioTestRunner(TwilioWhatsAppService twilioWhatsAppService) {
        this.twilioWhatsAppService = twilioWhatsAppService;
    }

    @Override
    public void run(String... args) {
        System.out.println("🚀 Sending test WhatsApp message...");

        twilioWhatsAppService.sendMessage(
                "+27782141216",
                "Hello, this is a test message from Spring Boot + Twilio!"
        );

        System.out.println("✅ Message triggered successfully");
    }
}
