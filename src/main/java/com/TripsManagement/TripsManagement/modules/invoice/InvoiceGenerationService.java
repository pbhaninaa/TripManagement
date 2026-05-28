package com.TripsManagement.TripsManagement.modules.invoice;

import com.TripsManagement.TripsManagement.common.enums.TripStatusEnum;
import com.TripsManagement.TripsManagement.modules.client.ClientEntity;
import com.TripsManagement.TripsManagement.modules.client.ClientRepository;
import com.TripsManagement.TripsManagement.modules.loan.LoanEntity;
import com.TripsManagement.TripsManagement.modules.loan.LoanRepository;
import com.TripsManagement.TripsManagement.modules.notification.NotificationService;
import com.TripsManagement.TripsManagement.modules.notification.WhatsAppMessageRequest;
import com.TripsManagement.TripsManagement.modules.payment.PaymentEntity;
import com.TripsManagement.TripsManagement.modules.payment.PaymentRepository;
import com.TripsManagement.TripsManagement.modules.tenant.TenantEntity;
import com.TripsManagement.TripsManagement.modules.trip.TripEntity;
import com.TripsManagement.TripsManagement.modules.trip.TripRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceGenerationService {

    private final InvoiceRepository invoiceRepository;
    private final TripRepository tripRepository;
    private final LoanRepository loanRepository;
    private final PaymentRepository paymentRepository;
    private final ClientRepository clientRepository;
    private final NotificationService notificationService;

    /**
     * MAIN ENTRY: Generate invoices for tenant
     */
    @Transactional
    public void generateInvoicesForTenant(
            TenantEntity tenant,
            LocalDate startDate,
            LocalDate endDate,
            YearMonth month
    ) {

        List<ClientEntity> clients =
                clientRepository.findByTenant_IdAndIsActiveTrue(tenant.getId());

        for (ClientEntity client : clients) {

            InvoiceEntity invoice = buildInvoice(
                    tenant,
                    client,
                    startDate,
                    endDate,
                    month
            );

            if (invoice.getGrossAmount().compareTo(BigDecimal.ZERO) > 0) {
                sendInvoiceViaWhatsApp(invoice, client);
            }
        }
    }

    /**
     * Build invoice for a single client
     */
    private InvoiceEntity buildInvoice(
            TenantEntity tenant,
            ClientEntity client,
            LocalDate startDate,
            LocalDate endDate,
            YearMonth month
    ) {

        // TRIPS
        List<TripEntity> trips =
                tripRepository.findTripsForClientInRange(client.getId(), startDate, endDate);

        BigDecimal tripsTotal = trips.stream()
                .filter(t -> t.getStatus() != TripStatusEnum.CANCELLED)
                .map(TripEntity::getTripCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int numTrips = (int) trips.stream()
                .filter(t -> t.getStatus() != TripStatusEnum.CANCELLED)
                .count();

        // LOANS
        BigDecimal loanInstallment = loanRepository.findActiveLoansForClient(client.getId())
                .stream()
                .filter(l -> l.getStatus() == LoanEntity.LoanStatus.ACTIVE)
                .filter(l -> l.getPaidInstallments() < l.getNumInstallments())
                .map(LoanEntity::getMonthlyInstallment)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // TOTAL
        BigDecimal grossAmount = tripsTotal.add(loanInstallment);

        // PAYMENTS
        BigDecimal paidAmount = paymentRepository.findPaymentsForClientInMonth(client.getId(), month)
                .stream()
                .filter(p -> p.getStatus() == PaymentEntity.PaymentStatus.COMPLETED)
                .map(PaymentEntity::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal outstanding = grossAmount.subtract(paidAmount);

        return InvoiceEntity.builder()
                .tenant(tenant)
                .client(client)
                .invoiceMonth(month.toString())
                .tripsTotal(tripsTotal)
                .numTrips(numTrips)
                .loanInstallment(loanInstallment)
                .grossAmount(grossAmount)
                .paidAmount(paidAmount)
                .outstandingBalance(outstanding)
                .status(outstanding.compareTo(BigDecimal.ZERO) == 0
                        ? InvoiceEntity.InvoiceStatus.PAID
                        : InvoiceEntity.InvoiceStatus.UNPAID)
                .issuedDate(LocalDateTime.now())
                .dueDate(LocalDateTime.now().plusDays(7))
                .build();
    }

    /**
     * Send invoice via WhatsApp
     */
    private void sendInvoiceViaWhatsApp(InvoiceEntity invoice, ClientEntity client) {

        String message = buildInvoiceMessage(invoice);

        WhatsAppMessageRequest request =
                new WhatsAppMessageRequest(client.getPhoneNumber(), message);

        notificationService.sendWhatsAppNotification(
                invoice.getTenant().getId(),
                request
        );

        invoice.setSentDate(LocalDateTime.now());
        invoice.setStatus(InvoiceEntity.InvoiceStatus.SENT);

        invoiceRepository.save(invoice);
    }

    /**
     * WhatsApp message
     */
    private String buildInvoiceMessage(InvoiceEntity invoice) {

        return "📋 Monthly Invoice\n\n" +
                "Month: " + invoice.getInvoiceMonth() + "\n" +
                "Trips: " + invoice.getNumTrips() + "\n" +
                "Trip Amount: " + invoice.getTripsTotal() + "\n" +
                "Loan: " + invoice.getLoanInstallment() + "\n\n" +
                "TOTAL: " + invoice.getGrossAmount() + "\n" +
                "PAID: " + invoice.getPaidAmount() + "\n" +
                "OUTSTANDING: " + invoice.getOutstandingBalance() + "\n\n" +
                "Status: " + invoice.getStatus();
    }
}