package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WastageAnalyticsDTO {
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer totalWastageRecords;
    private Integer totalQuantityMl;
    private BigDecimal totalCost;
    private Double averageWastagePerDay;
}
