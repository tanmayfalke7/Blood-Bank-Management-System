package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DailyCollectionReportDTO {
    private LocalDate reportDate;
    private Long totalUnitsCollected;
    private Integer totalVolumeMl;
    private Map<String, Long> collectionsByBloodGroup;
    private Map<String, Long> collectionsByDonorType;
    private Double averageVolumePerUnit;
    private Long eligibleDonors;
    private Long actualDonations;
}
