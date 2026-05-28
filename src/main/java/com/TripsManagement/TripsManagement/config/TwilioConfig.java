package com.TripsManagement.TripsManagement.config;

import com.twilio.Twilio;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
@Slf4j
public class TwilioConfig {

    @Value("${twilio.accountSid:${twilio.account.sid:}}")
    private String accountSid;

    @Value("${twilio.authToken:${twilio.auth.token:}}")
    private String authToken;

    @Value("${twilio.enabled:true}")
    private boolean enabled;

    @PostConstruct
    public void init() {
        if (!enabled) {
            log.info("Twilio is disabled");
            return;
        }

        if (accountSid == null || accountSid.isBlank() || authToken == null || authToken.isBlank()) {
            log.warn("Twilio is enabled but credentials are missing; skipping initialization");
            return;
        }

        Twilio.init(accountSid, authToken);
        log.info("Twilio initialized successfully");
    }
}
