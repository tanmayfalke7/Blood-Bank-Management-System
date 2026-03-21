package org.backend.bbms.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Audit Service for Enterprise Security
 * Phase 10: Security Hardening
 * 
 * Logs all security-relevant events for compliance and forensics
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {

    /**
     * Log authentication events
     */
    public void logAuthenticationSuccess(String username, String ipAddress, String userAgent) {
        log.info("AUDIT | AUTH_SUCCESS | User: {} | IP: {} | UserAgent: {} | Time: {}",
                username, ipAddress, userAgent, LocalDateTime.now());
    }

    public void logAuthenticationFailure(String username, String ipAddress, String reason) {
        log.warn("AUDIT | AUTH_FAILURE | User: {} | IP: {} | Reason: {} | Time: {}",
                username, ipAddress, reason, LocalDateTime.now());
    }

    public void logLogout(String username, String ipAddress) {
        log.info("AUDIT | LOGOUT | User: {} | IP: {} | Time: {}",
                username, ipAddress, LocalDateTime.now());
    }

    /**
     * Log authorization events
     */
    public void logAuthorizationFailure(String username, String resource, String action, String ipAddress) {
        log.warn("AUDIT | AUTHZ_FAILURE | User: {} | Resource: {} | Action: {} | IP: {} | Time: {}",
                username, resource, action, ipAddress, LocalDateTime.now());
    }

    /**
     * Log data access events
     */
    public void logDataAccess(String username, String resource, String resourceId, String action) {
        log.info("AUDIT | DATA_ACCESS | User: {} | Resource: {} | ID: {} | Action: {} | Time: {}",
                username, resource, resourceId, action, LocalDateTime.now());
    }

    public void logDataModification(String username, String resource, String resourceId, String action, String details) {
        log.info("AUDIT | DATA_MODIFY | User: {} | Resource: {} | ID: {} | Action: {} | Details: {} | Time: {}",
                username, resource, resourceId, action, details, LocalDateTime.now());
    }

    /**
     * Log security events
     */
    public void logSecurityEvent(String eventType, String username, String details, String severity) {
        log.warn("AUDIT | SECURITY_EVENT | Type: {} | User: {} | Details: {} | Severity: {} | Time: {}",
                eventType, username, details, severity, LocalDateTime.now());
    }

    public void logSuspiciousActivity(String username, String ipAddress, String activity, String details) {
        log.error("AUDIT | SUSPICIOUS_ACTIVITY | User: {} | IP: {} | Activity: {} | Details: {} | Time: {}",
                username, ipAddress, activity, details, LocalDateTime.now());
    }

    /**
     * Log administrative actions
     */
    public void logAdminAction(String adminUsername, String action, String targetResource, String details) {
        log.info("AUDIT | ADMIN_ACTION | Admin: {} | Action: {} | Target: {} | Details: {} | Time: {}",
                adminUsername, action, targetResource, details, LocalDateTime.now());
    }

    /**
     * Log configuration changes
     */
    public void logConfigurationChange(String username, String configKey, String oldValue, String newValue) {
        log.info("AUDIT | CONFIG_CHANGE | User: {} | Key: {} | Old: {} | New: {} | Time: {}",
                username, configKey, oldValue, newValue, LocalDateTime.now());
    }

    /**
     * Log system events
     */
    public void logSystemEvent(String eventType, String details) {
        log.info("AUDIT | SYSTEM_EVENT | Type: {} | Details: {} | Time: {}",
                eventType, details, LocalDateTime.now());
    }

    /**
     * Log error events
     */
    public void logError(String username, String operation, String errorMessage, String stackTrace) {
        log.error("AUDIT | ERROR | User: {} | Operation: {} | Error: {} | Time: {}",
                username, operation, errorMessage, LocalDateTime.now());
        if (stackTrace != null && !stackTrace.isEmpty()) {
            log.debug("Stack trace: {}", stackTrace);
        }
    }

    /**
     * Log compliance events
     */
    public void logComplianceEvent(String eventType, String username, String details) {
        log.info("AUDIT | COMPLIANCE | Type: {} | User: {} | Details: {} | Time: {}",
                eventType, username, details, LocalDateTime.now());
    }

    /**
     * Log data export events (GDPR, HIPAA compliance)
     */
    public void logDataExport(String username, String dataType, String format, String reason) {
        log.info("AUDIT | DATA_EXPORT | User: {} | DataType: {} | Format: {} | Reason: {} | Time: {}",
                username, dataType, format, reason, LocalDateTime.now());
    }

    /**
     * Log data deletion events (GDPR right to erasure)
     */
    public void logDataDeletion(String username, String dataType, String resourceId, String reason) {
        log.info("AUDIT | DATA_DELETION | User: {} | DataType: {} | ID: {} | Reason: {} | Time: {}",
                username, dataType, resourceId, reason, LocalDateTime.now());
    }
}
