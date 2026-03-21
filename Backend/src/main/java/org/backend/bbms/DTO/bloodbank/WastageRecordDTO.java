package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WastageRecordDTO {
    private Long wastageId;
    private Long bloodUnitId;
    private String bloodUnitBarcode;
    private Long componentId;
    private String componentCode;
    private String referenceType;       // BLOOD_UNIT or COMPONENT
    private String bloodGroup;
    private String componentType;
    private String wastageReason;
    private LocalDate wastageDate;
    private String disposalMethod;
    private LocalDate disposalDate;
    private Integer quantityMl;
    private Long disposedBy;
    private String disposedByUsername;
    private BigDecimal costValue;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
