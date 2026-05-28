package com.TripsManagement.TripsManagement.modules.payment;

import com.TripsManagement.TripsManagement.common.exceptions.ResourceNotFoundException;
import com.TripsManagement.TripsManagement.modules.client.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentEntity> recordPayment(
            @RequestParam UUID invoiceId,
            @RequestParam UUID clientId,
            @RequestBody PaymentRequestDto request) {
        try {
            PaymentEntity payment = paymentService.recordPaymentForInvoice(
                    invoiceId, clientId, request.getAmount(),
                    PaymentEntity.PaymentMethod.valueOf(request.getMethod()),
                    request.getReferenceNumber());
            return ResponseEntity.status(HttpStatus.CREATED).body(payment);
        } catch (BusinessException | ResourceNotFoundException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<PaymentEntity>> getClientPayments(@PathVariable UUID clientId) {
        List<PaymentEntity> payments = paymentService.getClientPayments(clientId);
        return ResponseEntity.ok(payments);
    }

    @GetMapping("/invoice/{invoiceId}")
    public ResponseEntity<List<PaymentEntity>> getInvoicePayments(@PathVariable UUID invoiceId) {
        List<PaymentEntity> payments = paymentService.getInvoicePayments(invoiceId);
        return ResponseEntity.ok(payments);
    }

    @PostMapping("/{paymentId}/confirm")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<PaymentEntity> confirmPayment(@PathVariable UUID paymentId) {
        try {
            PaymentEntity payment = paymentService.confirmPayment(paymentId);
            return ResponseEntity.ok(payment);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (BusinessException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @Data
    @AllArgsConstructor
    public static class PaymentRequestDto {
        private BigDecimal amount;
        private String method; // MPESA, BANK_TRANSFER, CASH, WHATSAPP, OTHER
        private String referenceNumber;
    }
}
