package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WastageTrendDTO {
    private String period;              // e.g., "2026-03" for monthly
    private Long count;
    private Integer totalQuantityMl;
    private BigDecimal totalCost;
}
