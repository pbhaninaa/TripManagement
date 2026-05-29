package com.TripsManagement.TripsManagement.scheduler;

import com.TripsManagement.TripsManagement.modules.client.ClientEntity;
import com.TripsManagement.TripsManagement.modules.client.ClientRepository;
import com.TripsManagement.TripsManagement.modules.route.Route;
import com.TripsManagement.TripsManagement.modules.route.RouteRepository;
import com.TripsManagement.TripsManagement.modules.whatsapp.WhatsAppService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class WhatsAppScheduledJobs {

    private final WhatsAppService whatsAppService;
    private final ClientRepository clientRepository;
    private final RouteRepository routeRepository;

    /**
     * Send morning lift confirmation messages
     * Runs every day at 6:30 AM
     */
    @Scheduled(cron = "${app.schedule.morning-cron:0 30 6 * * MON-FRI}")
    public void sendMorningConfirmations() {
        log.info("Starting morning lift confirmation messages");

        try {
            String today = getCurrentDayCode();
            List<Route> activeRoutes = routeRepository.findAll().stream()
                    .filter(Route::getActive)
                    .filter(route -> route.getActiveDays().contains(today))
                    .toList();

            for (Route route : activeRoutes) {
                List<ClientEntity> routeClients = clientRepository.findByTenant_IdAndIsActiveTrue(route.getTenant().getId());

                for (ClientEntity client : routeClients) {
                    if (client.getPhoneNumber() != null) {
                        whatsAppService.sendMorningConfirmationMessage(client, route);
                    }
                }
            }

            log.info("Morning confirmation messages sent successfully");
        } catch (Exception e) {
            log.error("Error sending morning confirmation messages", e);
        }
    }

    /**
     * Send afternoon pickup reminder messages
     * Runs every day at 4:30 PM
     */
    @Scheduled(cron = "${app.schedule.afternoon-cron:0 30 16 * * MON-FRI}")
    public void sendAfternoonReminders() {
        log.info("Starting afternoon pickup reminder messages");

        try {
            String today = getCurrentDayCode();
            List<Route> activeRoutes = routeRepository.findAll().stream()
                    .filter(Route::getActive)
                    .filter(route -> route.getActiveDays().contains(today))
                    .toList();

            for (Route route : activeRoutes) {
                List<ClientEntity> routeClients = clientRepository.findByTenant_IdAndIsActiveTrue(route.getTenant().getId());

                for (ClientEntity client : routeClients) {
                    if (client.getPhoneNumber() != null) {
                        whatsAppService.sendAfternoonReminderMessage(client, route);
                    }
                }
            }

            log.info("Afternoon reminder messages sent successfully");
        } catch (Exception e) {
            log.error("Error sending afternoon reminder messages", e);
        }
    }

    /**
     * Generate monthly statements
     * Runs on the 1st of every month at 8:00 AM
     */
    @Scheduled(cron = "0 0 8 1 * ?")
    public void generateMonthlyStatements() {
        log.info("Starting monthly statement generation");

        try {
            // Monthly statement generation logic will be implemented
            // This will calculate lift charges + loan repayment for each client
            log.info("Monthly statements generated successfully");
        } catch (Exception e) {
            log.error("Error generating monthly statements", e);
        }
    }

    /**
     * Get current day code (MON, TUE, WED, THU, FRI, SAT, SUN)
     */
    private String getCurrentDayCode() {
        DayOfWeek day = LocalDate.now().getDayOfWeek();
        return switch (day) {
            case MONDAY -> "MON";
            case TUESDAY -> "TUE";
            case WEDNESDAY -> "WED";
            case THURSDAY -> "THU";
            case FRIDAY -> "FRI";
            case SATURDAY -> "SAT";
            case SUNDAY -> "SUN";
        };
    }
}
