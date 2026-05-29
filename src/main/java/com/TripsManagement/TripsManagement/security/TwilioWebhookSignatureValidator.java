package com.TripsManagement.TripsManagement.security;

import com.twilio.security.RequestValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Slf4j
public class TwilioWebhookSignatureValidator {

  private final boolean validateSignature;
  private final String authToken;
  private final String publicWebhookBaseUrl;

  public TwilioWebhookSignatureValidator(
      @Value("${twilio.webhook.validate-signature:false}") boolean validateSignature,
      @Value("${twilio.authToken:}") String authToken,
      @Value("${app.webhook.public-base-url:}") String publicWebhookBaseUrl
  ) {
    this.validateSignature = validateSignature;
    this.authToken = authToken;
    this.publicWebhookBaseUrl = publicWebhookBaseUrl;
  }

  public boolean isValid(String signatureHeader, Map<String, String> params) {
    if (!validateSignature) {
      return true;
    }

    if (signatureHeader == null || signatureHeader.isBlank()) {
      log.warn("Missing X-Twilio-Signature header");
      return false;
    }

    if (authToken == null || authToken.isBlank()) {
      log.warn("Twilio auth token is not configured; cannot validate webhook signature");
      return false;
    }

    if (publicWebhookBaseUrl == null || publicWebhookBaseUrl.isBlank()) {
      log.warn("app.webhook.public-base-url is not configured; cannot validate webhook signature");
      return false;
    }

    String webhookUrl = publicWebhookBaseUrl.replaceAll("/$", "") + "/api/whatsapp/webhook";
    return new RequestValidator(authToken).validate(webhookUrl, params, signatureHeader);
  }
}
