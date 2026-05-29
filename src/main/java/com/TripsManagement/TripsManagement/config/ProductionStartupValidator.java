package com.TripsManagement.TripsManagement.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Profile("prod")
@Slf4j
public class ProductionStartupValidator {

    @Value("${app.jwt.secret:}")
    private String jwtSecret;

    @Value("${spring.datasource.password:}")
    private String datasourcePassword;

    @Value("${twilio.enabled:false}")
    private boolean twilioEnabled;

    @Value("${twilio.accountSid:}")
    private String twilioAccountSid;

    @Value("${twilio.authToken:}")
    private String twilioAuthToken;

    @Value("${twilio.webhook.validate-signature:false}")
    private boolean validateWebhookSignature;

    @Value("${app.webhook.public-base-url:}")
    private String webhookPublicBaseUrl;

    @EventListener(ApplicationReadyEvent.class)
    public void validateProductionConfig() {
        if (jwtSecret == null || jwtSecret.length() < 32) {
            throw new IllegalStateException(
                    "Production startup failed: JWT_SECRET must be set and at least 32 characters."
            );
        }

        if (datasourcePassword == null || datasourcePassword.isBlank()) {
            throw new IllegalStateException(
                    "Production startup failed: SPRING_DATASOURCE_PASSWORD must be set."
            );
        }

        if (twilioEnabled) {
            if (twilioAccountSid == null || twilioAccountSid.isBlank()
                    || twilioAuthToken == null || twilioAuthToken.isBlank()) {
                throw new IllegalStateException(
                        "Production startup failed: TWILIO_ACCOUNT_SID and TWILIO_AUTH_TOKEN are required when TWILIO_ENABLED=true."
                );
            }

            if (validateWebhookSignature && (webhookPublicBaseUrl == null || webhookPublicBaseUrl.isBlank())) {
                throw new IllegalStateException(
                        "Production startup failed: WEBHOOK_PUBLIC_BASE_URL must be set when webhook signature validation is enabled."
                );
            }
        }

        log.info("Production configuration validation passed.");
    }
}
