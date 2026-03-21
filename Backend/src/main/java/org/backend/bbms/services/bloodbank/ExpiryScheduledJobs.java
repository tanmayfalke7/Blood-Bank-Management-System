package org.backend.bbms.services.bloodbank;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExpiryScheduledJobs {

    private final ExpiryManagementService expiryService;

    /**
     * Scheduled job to process expired units
     * Runs daily at midnight (00:00)
     * Cron: second minute hour day month weekday
     */
    @Scheduled(cron = "0 0 0 * * *")
    public void processExpiredUnitsJob() {
        log.info("=== Starting scheduled job: Process Expired Units ===");
        try {
            expiryService.processExpiredUnits();
            log.info("=== Completed scheduled job: Process Expired Units ===");
        } catch (Exception e) {
            log.error("Error in processExpiredUnitsJob: {}", e.getMessage(), e);
        }
    }

    /**
     * Scheduled job to generate expiry alerts
     * Runs every hour at minute 0
     * Cron: second minute hour day month weekday
     */
    @Scheduled(cron = "0 0 * * * *")
    public void generateExpiryAlertsJob() {
        log.info("=== Starting scheduled job: Generate Expiry Alerts ===");
        try {
            expiryService.generateExpiryAlerts();
            log.info("=== Completed scheduled job: Generate Expiry Alerts ===");
        } catch (Exception e) {
            log.error("Error in generateExpiryAlertsJob: {}", e.getMessage(), e);
        }
    }
}
