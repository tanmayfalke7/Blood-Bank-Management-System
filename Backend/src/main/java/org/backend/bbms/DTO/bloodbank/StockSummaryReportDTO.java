package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockSummaryReportDTO {
    private LocalDate reportDate;
    private Long totalBloodUnits;
    private Long totalComponents;
    private Long availableUnits;
    private Long reservedUnits;
    private Long issuedUnits;
    private Map<String, Long> stockByBloodGroup;
    private Map<String, Long> stockByComponentType;
    private List<LowStockItemDTO> lowStockItems;
    private List<ExpiringItemDTO> expiringItems;
}
