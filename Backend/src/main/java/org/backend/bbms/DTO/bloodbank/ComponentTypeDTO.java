package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComponentTypeDTO {
    private Long componentTypeId;
    private String name;
    private String description;
    private BigDecimal storageTempMin;
    private BigDecimal storageTempMax;
    private Integer defaultExpiryDays;
    private String storageRequirements;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
