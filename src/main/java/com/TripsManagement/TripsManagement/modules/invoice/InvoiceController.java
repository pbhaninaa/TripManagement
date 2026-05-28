package com.TripsManagement.TripsManagement.modules.invoice;

import com.TripsManagement.TripsManagement.common.exceptions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceRepository invoiceRepository;

    @GetMapping("/client/{clientId}")
    @PreAuthorize("hasRole('TENANT_ADMIN') or hasRole('TENANT_CLIENT')")
    public ResponseEntity<List<InvoiceEntity>> getClientInvoices(@PathVariable UUID clientId) {
        List<InvoiceEntity> invoices = invoiceRepository.findByClientId(clientId);
        return ResponseEntity.ok(invoices);
    }

    @GetMapping("/{invoiceId}")
    public ResponseEntity<InvoiceEntity> getInvoice(@PathVariable UUID invoiceId) {
        try {
            InvoiceEntity invoice = invoiceRepository.findById(invoiceId)
                    .orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));
            return ResponseEntity.ok(invoice);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{invoiceId}/send")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<?> sendInvoice(@PathVariable UUID invoiceId) {
        try {
            InvoiceEntity invoice = invoiceRepository.findById(invoiceId)
                    .orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));

            invoice.setSentDate(java.time.LocalDateTime.now());
            invoice.setStatus(InvoiceEntity.InvoiceStatus.SENT);
            invoiceRepository.save(invoice);

            return ResponseEntity.ok().body("{\"message\": \"Invoice sent\"}");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/tenant/{tenantId}/unpaid")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<List<InvoiceEntity>> getUnpaidInvoices(@PathVariable UUID tenantId) {
        List<InvoiceEntity> invoices = invoiceRepository.findUnpaidInvoicesForTenant(tenantId);
        return ResponseEntity.ok(invoices);
    }

    @GetMapping("/tenant/{tenantId}/partially-paid")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<List<InvoiceEntity>> getPartiallyPaidInvoices(@PathVariable UUID tenantId) {
        List<InvoiceEntity> invoices = invoiceRepository.findPartiallyPaidInvoicesForTenant(tenantId);
        return ResponseEntity.ok(invoices);
    }
}
