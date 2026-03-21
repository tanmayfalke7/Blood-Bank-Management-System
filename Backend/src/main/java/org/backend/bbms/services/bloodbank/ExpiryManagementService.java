package org.backend.bbms.services.bloodbank;

import org.backend.bbms.DTO.bloodbank.ExpiryAlertDTO;
import org.backend.bbms.DTO.bloodbank.ExpiryReportDTO;
import org.backend.bbms.DTO.bloodbank.ExpiryStatisticsDTO;
import org.backend.bbms.DTO.bloodbank.FEFORecommendationDTO;
import org.backend.bbms.entity.Donor;

import java.time.LocalDate;
import java.util.List;

public interface ExpiryManagementService {
    
    /**
     * Get units expiring today
     */
    ExpiryReportDTO getUnitsExpiringToday();
    
    /**
     * Get units expiring in specified number of days
     */
    ExpiryReportDTO getUnitsExpiringInDays(int days);
    
    /**
     * Get units expiring this week (7 days)
     */
    ExpiryReportDTO getUnitsExpiringThisWeek();
    
    /**
     * Get units expiring this month (30 days)
     */
    ExpiryReportDTO getUnitsExpiringThisMonth();
    
    /**
     * Get already expired units
     */
    ExpiryReportDTO getExpiredUnits();
    
    /**
     * Process expired units - mark as EXPIRED (scheduled job)
     */
    void processExpiredUnits();
    
    /**
     * Get FEFO recommendations for blood group and component type
     */
    List<FEFORecommendationDTO> getFEFORecommendations(Donor.BloodGroup bloodGroup, Long componentTypeId, int limit);
    
    /**
     * Get expiry statistics for date range
     */
    ExpiryStatisticsDTO getExpiryStatistics(LocalDate startDate, LocalDate endDate);
    
    /**
     * Generate expiry alerts (scheduled job)
     */
    void generateExpiryAlerts();
}
