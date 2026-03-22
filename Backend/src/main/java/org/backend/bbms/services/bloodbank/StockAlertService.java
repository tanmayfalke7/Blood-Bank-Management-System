package org.backend.bbms.services.bloodbank;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.bloodbank.StockAlertDTO;
import org.backend.bbms.entity.StockAlert;
import org.backend.bbms.entity.User;
import org.backend.bbms.exception.ResourceNotFoundException;
import org.backend.bbms.repositories.StockAlertRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class StockAlertService {

    private final StockAlertRepository alertRepository;

    @Transactional(readOnly = true)
    public List<StockAlertDTO> getAllAlerts() {
        log.info("Fetching all alerts");
        return alertRepository.findAllOrderByCreatedAtDesc().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StockAlertDTO> getUnacknowledgedAlerts() {
        log.info("Fetching unacknowledged alerts");
        return alertRepository.findUnacknowledgedAlerts().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StockAlertDTO> getAlertsBySeverity(StockAlert.Severity severity) {
        log.info("Fetching alerts by severity: {}", severity);
        return alertRepository.findUnacknowledgedBySeverity(severity).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StockAlertDTO> getAlertsByType(StockAlert.AlertType alertType) {
        log.info("Fetching alerts by type: {}", alertType);
        return alertRepository.findByAlertType(alertType).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public StockAlertDTO acknowledgeAlert(Long alertId, User currentUser) {
        log.info("Acknowledging alert ID: {} by user: {}", alertId, currentUser.getUsername());

        StockAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found with id: " + alertId));

        if (alert.getIsAcknowledged()) {
            log.warn("Alert {} is already acknowledged", alertId);
        }

        alert.setIsAcknowledged(true);
        alert.setAcknowledgedBy(currentUser);
        alert.setAcknowledgedAt(LocalDateTime.now());

        StockAlert updated = alertRepository.save(alert);
        log.info("Alert acknowledged successfully");
        return convertToDTO(updated);
    }

    @Transactional
    public void deleteAlert(Long alertId) {
        log.info("Deleting alert ID: {}", alertId);
        if (!alertRepository.existsById(alertId)) {
            throw new ResourceNotFoundException("Alert not found with id: " + alertId);
        }
        alertRepository.deleteById(alertId);
        log.info("Alert deleted successfully");
    }

    @Transactional(readOnly = true)
    public long getUnacknowledgedCount() {
        return alertRepository.countUnacknowledged();
    }

    @Transactional(readOnly = true)
    public long getCriticalUnacknowledgedCount() {
        return alertRepository.countCriticalUnacknowledged();
    }

    private StockAlertDTO convertToDTO(StockAlert alert) {
        return StockAlertDTO.builder()
                .alertId(alert.getAlertId())
                .alertType(alert.getAlertType())
                .bloodGroup(alert.getBloodGroup())
                .componentTypeId(alert.getComponentType() != null ? alert.getComponentType().getComponentTypeId() : null)
                .componentTypeName(alert.getComponentType() != null ? alert.getComponentType().getName() : null)
                .alertMessage(alert.getAlertMessage())
                .severity(alert.getSeverity())
                .isAcknowledged(alert.getIsAcknowledged())
                .acknowledgedBy(alert.getAcknowledgedBy() != null ? alert.getAcknowledgedBy().getUserId() : null)
                .acknowledgedByUsername(alert.getAcknowledgedBy() != null ? alert.getAcknowledgedBy().getUsername() : null)
                .acknowledgedAt(alert.getAcknowledgedAt())
                .createdAt(alert.getCreatedAt())
                .build();
    }
}
