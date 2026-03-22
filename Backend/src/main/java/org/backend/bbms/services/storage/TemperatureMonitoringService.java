package org.backend.bbms.services.storage;

import org.backend.bbms.DTO.storage.TemperatureLogCreateDTO;
import org.backend.bbms.DTO.storage.TemperatureLogDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface TemperatureMonitoringService {
    
    TemperatureLogDTO recordTemperature(TemperatureLogCreateDTO dto, Long userId);
    
    Page<TemperatureLogDTO> getTemperatureLogsForLocation(Long locationId, Pageable pageable);
    
    List<TemperatureLogDTO> getTemperatureDeviations(LocalDate startDate, LocalDate endDate);
    
    List<TemperatureLogDTO> getRecentTemperatureLogs(int limit);
    
    boolean checkTemperatureDeviation(Long locationId, java.math.BigDecimal temperature);
    
    void generateTemperatureAlert(Long tempLogId);
    
    List<TemperatureLogDTO> getTemperatureAlertsForLocation(Long locationId);
    
    List<TemperatureLogDTO> getDeviationsToday();
    
    List<TemperatureLogDTO> getDeviationsThisWeek();
    
    List<TemperatureLogDTO> getLatestLogsForLocation(Long locationId, int limit);
}
