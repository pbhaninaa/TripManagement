package com.TripsManagement.TripsManagement.modules.payment;

import com.TripsManagement.TripsManagement.common.exceptions.ResourceNotFoundException;
import com.TripsManagement.TripsManagement.modules.client.BusinessException;
import com.TripsManagement.TripsManagement.modules.invoice.InvoiceEntity;
import com.TripsManagement.TripsManagement.modules.invoice.InvoiceRepository;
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
public class PaymentService {

        private final PaymentRepository paymentRepository;
        private final InvoiceRepository invoiceRepository;
        private final NotificationService notificationService;

        /**
         * Record payment for invoice
         */
        @Transactional
        public PaymentEntity recordPaymentForInvoice(UUID invoiceId, UUID clientId,
                        BigDecimal amount, PaymentEntity.PaymentMethod method,
                        String referenceNumber) throws ResourceNotFoundException, BusinessException {

                InvoiceEntity invoice = invoiceRepository.findById(invoiceId)
                                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));

                if (!invoice.getClient().getId().equals(clientId)) {
                        throw new BusinessException("Unauthorized: Invoice does not belong to this client");
                }

                if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                        throw new BusinessException("Payment amount must be greater than 0");
                }

                PaymentEntity payment = PaymentEntity.builder()
                                .tenant(invoice.getTenant())
                                .client(invoice.getClient())
                                .invoiceId(invoiceId)
                                .amount(amount)
                                .paymentMethod(method)
                                .referenceNumber(referenceNumber)
                                .status(PaymentEntity.PaymentStatus.PENDING)
                                .paidOn(LocalDateTime.now())
                                .build();

                payment = paymentRepository.save(payment);
                confirmPayment(payment.getId());
                updateInvoiceBalance(invoice, amount);
                sendPaymentConfirmation(payment, invoice);

                return payment;
        }

        /**
         * Confirm pending payment
         */
        @Transactional
        public PaymentEntity confirmPayment(UUID paymentId) throws ResourceNotFoundException {
                PaymentEntity payment = paymentRepository.findById(paymentId)
                                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

                if (payment.getStatus() == PaymentEntity.PaymentStatus.COMPLETED) {
                        throw new BusinessException("Payment already confirmed");
                }

                payment.setStatus(PaymentEntity.PaymentStatus.COMPLETED);
                return paymentRepository.save(payment);
        }

        /**
         * Get all payments for client
         */
        public List<PaymentEntity> getClientPayments(UUID clientId) {
                return paymentRepository.findByClientId(clientId);
        }

        /**
         * Get payments for specific invoice
         */
        public List<PaymentEntity> getInvoicePayments(UUID invoiceId) {
                return paymentRepository.findByInvoiceId(invoiceId);
        }

        /**
         * Update invoice balance after payment
         */
        @Transactional
        protected void updateInvoiceBalance(InvoiceEntity invoice, BigDecimal paymentAmount) {
                BigDecimal newPaidAmount = invoice.getPaidAmount().add(paymentAmount);
                invoice.setPaidAmount(newPaidAmount);

                BigDecimal newOutstanding = invoice.getGrossAmount().subtract(newPaidAmount);
                invoice.setOutstandingBalance(
                                newOutstanding.compareTo(BigDecimal.ZERO) > 0 ? newOutstanding : BigDecimal.ZERO);

                if (newOutstanding.compareTo(BigDecimal.ZERO) <= 0) {
                        invoice.setStatus(InvoiceEntity.InvoiceStatus.PAID);
                        invoice.setPaidDate(LocalDateTime.now());
                } else if (newPaidAmount.compareTo(BigDecimal.ZERO) > 0) {
                        invoice.setStatus(InvoiceEntity.InvoiceStatus.PARTIALLY_PAID);
                }

                invoiceRepository.save(invoice);
        }

        /**
         * Send payment confirmation via WhatsApp
         */
        private void sendPaymentConfirmation(PaymentEntity payment, InvoiceEntity invoice) {
                try {
                        String message = "✅ *Payment Received*\n\n" +
                                        "Amount: " + payment.getAmount() + "\n" +
                                        "Reference: " + payment.getReferenceNumber() + "\n" +
                                        "Date: " + LocalDateTime.now() + "\n\n" +
                                        "Invoice #" + invoice.getInvoiceNumber() + "\n" +
                                        "Outstanding: " + invoice.getOutstandingBalance();

                        WhatsAppMessageRequest request = new WhatsAppMessageRequest(
                                        payment.getClient().getPhoneNumber(), message);
                        notificationService.sendWhatsAppNotification(payment.getTenant().getId(), request);
                } catch (Exception e) {
                        System.err.println("Failed to send payment confirmation: " + e.getMessage());
                }
        }
}