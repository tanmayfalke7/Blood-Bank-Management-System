package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UtilizationReportDTO {
    private LocalDate startDate;
    private LocalDate endDate;
    private Long totalCollected;
    private Long totalIssued;
    private Long totalWasted;
    private Long totalTransferredOut;
    private Long totalTransferredIn;
    private Double utilizationRate; // (issued / collected) * 100
    private Double wastageRate; // (wasted / collected) * 100
    private Long currentStock;
    private Long expiredUnits;
}
