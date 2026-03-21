package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.backend.bbms.entity.Donor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockSummaryDTO {
    private Donor.BloodGroup bloodGroup;
    private String componentTypeName;
    private Long availableCount;
    private Long reservedCount;
    private Long issuedCount;
    private Long totalCount;
    private Integer minimumUnits;
    private Integer criticalUnits;
    private String stockStatus; // OK, LOW, CRITICAL
}
