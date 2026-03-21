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
public class WastageRecordCreateDTO {
    private Long bloodUnitId;           // Optional (either bloodUnitId or componentId)
    private Long componentId;           // Optional
    private String wastageReason;       // EXPIRED, CONTAMINATED, DAMAGED, etc.
    private LocalDate wastageDate;
    private String disposalMethod;
    private LocalDate disposalDate;
    private Integer quantityMl;
    private BigDecimal costValue;       // Optional, will be auto-calculated if not provided
    private String notes;
}
