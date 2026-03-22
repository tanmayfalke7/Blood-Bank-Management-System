package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DailyIssueReportDTO {
    private LocalDate reportDate;
    private Long totalUnitsIssued;
    private Long totalComponentsIssued;
    private Integer totalVolumeMl;
    private Map<String, Long> issuesByBloodGroup;
    private Map<String, Long> issuesByComponentType;
    private Long emergencyIssues;
    private Long scheduledIssues;
}
