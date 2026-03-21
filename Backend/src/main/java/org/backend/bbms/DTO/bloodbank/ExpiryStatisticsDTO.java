package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpiryStatisticsDTO {
    private LocalDate startDate;
    private LocalDate endDate;
    
    // Overall statistics
    private Integer totalExpiredUnits;
    private Integer totalExpiredComponents;
    private Integer totalExpiredVolumeMl;
    private Double wastagePercentage;
    
    // Expiry by blood group
    private Map<String, Integer> expiredByBloodGroup;
    
    // Expiry by component type
    private Map<String, Integer> expiredByComponentType;
    
    // Expiry by month (for trend analysis)
    private Map<String, Integer> expiredByMonth;
    
    // Current expiry risk
    private Integer expiringToday;
    private Integer expiringThisWeek;
    private Integer expiringThisMonth;
    
    // Wastage cost (if applicable)
    private Double estimatedWastageCost;
}
