package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpiryReportDTO {
    private String reportType; // "TODAY", "WEEK", "MONTH", "EXPIRED"
    private LocalDate reportDate;
    private Integer totalItems;
    private Integer bloodUnitsCount;
    private Integer componentsCount;
    private Integer totalVolumeMl;
    private List<ExpiryAlertDTO> items;
    
    // Summary by blood group
    private java.util.Map<String, Integer> countByBloodGroup;
    
    // Summary by component type
    private java.util.Map<String, Integer> countByComponentType;
    
    // Priority breakdown
    private Integer criticalCount;
    private Integer highCount;
    private Integer mediumCount;
    private Integer lowCount;
}
