package org.backend.bbms.services.storage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.storage.TemperatureLogCreateDTO;
import org.backend.bbms.DTO.storage.TemperatureLogDTO;
import org.backend.bbms.entity.StockAlert;
import org.backend.bbms.entity.StorageLocation;
import org.backend.bbms.entity.TemperatureLog;
import org.backend.bbms.entity.User;
import org.backend.bbms.exception.ResourceNotFoundException;
import org.backend.bbms.repositories.StockAlertRepository;
import org.backend.bbms.repositories.StorageLocationRepository;
import org.backend.bbms.repositories.TemperatureLogRepository;
import org.backend.bbms.repositories.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TemperatureMonitoringServiceImpl implements TemperatureMonitoringService {

    private final TemperatureLogRepository temperatureLogRepository;
    private final StorageLocationRepository storageLocationRepository;
    private final UserRepository userRepository;
    private final StockAlertRepository stockAlertRepository;

    @Override
    @Transactional
    public TemperatureLogDTO recordTemperature(TemperatureLogCreateDTO dto, Long userId) {
        log.info("Recording temperature for location: {}", dto.getStorageLocationId());
        
        StorageLocation location = storageLocationRepository.findById(dto.getStorageLocationId())
            .orElseThrow(() -> new ResourceNotFoundException("Storage location not found with id: " + dto.getStorageLocationId()));
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        
        TemperatureLog tempLog = new TemperatureLog();
        tempLog.setStorageLocation(location);
        tempLog.setRecordedTemperature(dto.getRecordedTemperature());
        tempLog.setRecordedAt(LocalDateTime.now());
        tempLog.setRecordedBy(user);
        tempLog.setNotes(dto.getNotes());
        
        // Check for temperature deviation
        tempLog.checkDeviation(location.getTemperatureMin(), location.getTemperatureMax());
        
        TemperatureLog saved = temperatureLogRepository.save(tempLog);
        log.info("Temperature recorded successfully for location: {}", location.getLocationCode());
        
        // Generate alert if deviation detected
        if (saved.getIsDeviation()) {
            log.warn("Temperature deviation detected for location {}: {} °C", 
                     location.getLocationCode(), saved.getRecordedTemperature());
            generateTemperatureAlert(saved.getTempLogId());
        }
        
        return convertToDTO(saved);
    }

    @Override
    public Page<TemperatureLogDTO> getTemperatureLogsForLocation(Long locationId, Pageable pageable) {
        log.debug("Fetching temperature logs for location: {}", locationId);
        
        return temperatureLogRepository.findByStorageLocationStorageLocationId(locationId, pageable)
            .map(this::convertToDTO);
    }

    @Override
    public List<TemperatureLogDTO> getTemperatureDeviations(LocalDate startDate, LocalDate endDate) {
        log.debug("Fetching temperature deviations from {} to {}", startDate, endDate);
        
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);
        
        return temperatureLogRepository.findDeviationsBetween(startDateTime, endDateTime).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Override
    public List<TemperatureLogDTO> getRecentTemperatureLogs(int limit) {
        log.debug("Fetching recent temperature logs, limit: {}", limit);
        
        Pageable pageable = PageRequest.of(0, limit);
        return temperatureLogRepository.findRecentLogs(pageable).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Override
    public boolean checkTemperatureDeviation(Long locationId, BigDecimal temperature) {
        log.debug("Checking temperature deviation for location: {}", locationId);
        
        StorageLocation location = storageLocationRepository.findById(locationId)
            .orElseThrow(() -> new ResourceNotFoundException("Storage location not found with id: " + locationId));
        
        return temperature.compareTo(location.getTemperatureMin()) < 0 || 
               temperature.compareTo(location.getTemperatureMax()) > 0;
    }

    @Override
    @Transactional
    public void generateTemperatureAlert(Long tempLogId) {
        log.info("Generating temperature alert for log: {}", tempLogId);
        
        TemperatureLog tempLog = temperatureLogRepository.findById(tempLogId)
            .orElseThrow(() -> new ResourceNotFoundException("Temperature log not found with id: " + tempLogId));
        
        if (!tempLog.getIsDeviation()) {
            log.debug("No deviation detected, skipping alert generation");
            return;
        }
        
        StorageLocation location = tempLog.getStorageLocation();
        
        // Create stock alert for temperature deviation
        StockAlert alert = new StockAlert();
        alert.setAlertType(StockAlert.AlertType.TEMP_DEVIATION);
        alert.setAlertMessage(String.format(
            "Temperature deviation detected at %s: %.2f°C (Range: %.2f°C to %.2f°C) - %s",
            location.getLocationName(),
            tempLog.getRecordedTemperature(),
            location.getTemperatureMin(),
            location.getTemperatureMax(),
            tempLog.getDeviationType().name()
        ));
        alert.setSeverity(StockAlert.Severity.CRITICAL);
        alert.setIsAcknowledged(false);
        alert.setCreatedAt(LocalDateTime.now());
        
        stockAlertRepository.save(alert);
        log.info("Temperature alert generated successfully for location: {}", location.getLocationCode());
    }

    @Override
    public List<TemperatureLogDTO> getTemperatureAlertsForLocation(Long locationId) {
        log.debug("Fetching temperature alerts for location: {}", locationId);
        
        return temperatureLogRepository.findByStorageLocationStorageLocationIdOrderByRecordedAtDesc(locationId).stream()
            .filter(TemperatureLog::getIsDeviation)
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Override
    public List<TemperatureLogDTO> getDeviationsToday() {
        log.debug("Fetching temperature deviations for today");
        
        LocalDate today = LocalDate.now();
        return getTemperatureDeviations(today, today);
    }

    @Override
    public List<TemperatureLogDTO> getDeviationsThisWeek() {
        log.debug("Fetching temperature deviations for this week");
        
        LocalDate today = LocalDate.now();
        LocalDate weekAgo = today.minusDays(7);
        return getTemperatureDeviations(weekAgo, today);
    }

    @Override
    public List<TemperatureLogDTO> getLatestLogsForLocation(Long locationId, int limit) {
        log.debug("Fetching latest {} temperature logs for location: {}", limit, locationId);
        
        Pageable pageable = PageRequest.of(0, limit);
        return temperatureLogRepository.findLatestByLocation(locationId, pageable).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    // Helper method
    
    private TemperatureLogDTO convertToDTO(TemperatureLog log) {
        return TemperatureLogDTO.builder()
            .tempLogId(log.getTempLogId())
            .storageLocationId(log.getStorageLocation().getStorageLocationId())
            .locationCode(log.getStorageLocation().getLocationCode())
            .locationName(log.getStorageLocation().getLocationName())
            .recordedTemperature(log.getRecordedTemperature())
            .recordedAt(log.getRecordedAt())
            .recordedBy(log.getRecordedBy().getUserId())
            .recordedByUsername(log.getRecordedBy().getUsername())
            .isDeviation(log.getIsDeviation())
            .deviationType(log.getDeviationType() != null ? log.getDeviationType().name() : TemperatureLog.DeviationType.NORMAL.name())
            .notes(log.getNotes())
            .createdAt(log.getCreatedAt())
            .build();
    }
}
