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
public class WastageByComponentDTO {
    private String componentType;
    private Long count;
    private Integer totalQuantityMl;
    private BigDecimal totalCost;
}
