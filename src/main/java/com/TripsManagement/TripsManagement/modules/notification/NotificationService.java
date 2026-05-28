package com.TripsManagement.TripsManagement.modules.notification;

import com.TripsManagement.TripsManagement.common.enums.NotificationStatusEnum;
import com.TripsManagement.TripsManagement.common.enums.NotificationType;
import com.TripsManagement.TripsManagement.modules.tenant.TenantContextManager;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import com.TripsManagement.TripsManagement.modules.tenant.TenantRepository;
import com.TripsManagement.TripsManagement.services.TwilioWhatsAppService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final TwilioWhatsAppService twilioService;
    private final NotificationLogRepository notificationLogRepository;
    private final TenantRepository tenantRepository;

    @Async
    @Transactional
    @Retryable(
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2)
    )
    public void sendWhatsAppNotification(
            UUID tenantId,
            WhatsAppMessageRequest request) {

        TenantEntity tenant = tenantRepository.findById(tenantId)
                .orElse(null);

        NotificationLogEntity notificationLog = NotificationLogEntity.builder()
                .recipient(request.to())
                .message(request.message())
                .type(NotificationType.WHATSAPP)
                .status(NotificationStatusEnum.PENDING)
                .tenant(tenant)
                .sentAt(LocalDateTime.now())
                .build();

        try {
            notificationLog.setStatus(NotificationStatusEnum.SENDING);
            notificationLogRepository.save(notificationLog);

            twilioService.sendMessage(request.to(), request.message());

            notificationLog.setStatus(NotificationStatusEnum.SENT);
            notificationLog.setDeliveredAt(LocalDateTime.now());

            log.info("WhatsApp notification sent successfully to: {}", request.to());

        } catch (Exception e) {

            notificationLog.setStatus(NotificationStatusEnum.FAILED);
            notificationLog.setErrorMessage(e.getMessage());

            log.error("Failed to send WhatsApp notification to: {}", request.to(), e);

        } finally {
            notificationLogRepository.save(notificationLog);
        }
    }
    @Async
    public void sendTripApprovalNotification(String customerWhatsApp, String customerName, String destination) {
        String message = String.format(
            "Hello %s! 🎉 Great news! Your trip loan to %s has been approved. " +
            "Please contact us for further details.",
            customerName, destination
        );
        
        WhatsAppMessageRequest request = new WhatsAppMessageRequest(customerWhatsApp, message);
        UUID tenantId = TenantContextManager.getTenantId();
        sendWhatsAppNotification(tenantId, request);
    }

    @Async
    public void sendPaymentReminderNotification(String customerWhatsApp, String customerName, String amount) {
        String message = String.format(
            "Hello %s! This is a friendly reminder that your payment of %s is due soon. " +
            "Please ensure timely payment to avoid any penalties.",
            customerName, amount
        );
        
        WhatsAppMessageRequest request = new WhatsAppMessageRequest(customerWhatsApp, message);
        UUID tenantId = TenantContextManager.getTenantId();
        sendWhatsAppNotification(tenantId, request);
    }

    @Async
    public void sendCustomNotification(String to, String message) {
        WhatsAppMessageRequest request = new WhatsAppMessageRequest(to, message);
        UUID tenantId = TenantContextManager.getTenantId();
        sendWhatsAppNotification(tenantId, request);
    }

    @Transactional(readOnly = true)
    public NotificationLogEntity getNotificationById(UUID id) {
        UUID tenantId = TenantContextManager.getTenantId();
        return notificationLogRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
    }
}
