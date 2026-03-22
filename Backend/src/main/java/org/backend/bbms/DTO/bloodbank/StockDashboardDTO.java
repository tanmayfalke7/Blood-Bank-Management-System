package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockDashboardDTO {
    private Long totalBloodUnitsAvailable;
    private Long totalComponentsAvailable;
    private Long totalUnitsReserved;
    private Long totalUnitsExpired;
    private Long unitsExpiringIn7Days;
    private Long unitsExpiringIn30Days;
    private Integer activeAlertsCount;
    private Integer criticalAlertsCount;
    
    private Map<String, Long> bloodUnitsByGroup;
    private Map<String, Long> componentsByType;
    private List<StockAlertDTO> recentAlerts;
    private List<StockSummaryDTO> stockSummary;
}
