package org.backend.bbms.services.bloodbank;

import org.backend.bbms.DTO.bloodbank.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface WastageManagementService {

    /**
     * Record new wastage
     */
    WastageRecordDTO recordWastage(WastageRecordCreateDTO dto, Long userId);

    /**
     * Get wastage records with pagination and filters
     */
    Page<WastageRecordDTO> getWastageRecords(
            String reason, 
            LocalDate startDate, 
            LocalDate endDate, 
            Pageable pageable
    );

    /**
     * Get wastage record by ID
     */
    WastageRecordDTO getWastageById(Long wastageId);

    /**
     * Update wastage record
     */
    WastageRecordDTO updateWastage(Long wastageId, WastageRecordCreateDTO dto);

    /**
     * Get wastage analytics dashboard
     */
    WastageAnalyticsDTO getWastageAnalytics(LocalDate startDate, LocalDate endDate);

    /**
     * Get wastage grouped by reason
     */
    List<WastageByReasonDTO> getWastageByReason(LocalDate startDate, LocalDate endDate);

    /**
     * Get wastage grouped by blood group
     */
    List<WastageByBloodGroupDTO> getWastageByBloodGroup(LocalDate startDate, LocalDate endDate);

    /**
     * Get wastage grouped by component type
     */
    List<WastageByComponentDTO> getWastageByComponentType(LocalDate startDate, LocalDate endDate);

    /**
     * Get wastage trends over time
     */
    List<WastageTrendDTO> getWastageTrends(LocalDate startDate, LocalDate endDate);

    /**
     * Get total wastage cost
     */
    BigDecimal getTotalWastageCost(LocalDate startDate, LocalDate endDate);

    /**
     * Auto-create wastage record for expired blood unit
     */
    void createWastageForExpiredUnit(Long bloodUnitId, Long userId);

    /**
     * Auto-create wastage record for expired component
     */
    void createWastageForExpiredComponent(Long componentId, Long userId);
}
