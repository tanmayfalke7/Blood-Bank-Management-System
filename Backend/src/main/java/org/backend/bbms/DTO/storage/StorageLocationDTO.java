package org.backend.bbms.DTO.storage;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StorageLocationDTO {
    private Long storageLocationId;
    private String locationCode;
    private String locationName;
    private String locationType;
    private BigDecimal temperatureMin;
    private BigDecimal temperatureMax;
    private Integer capacityUnits;
    private Integer currentOccupancy;
    private Integer availableCapacity;
    private Double occupancyPercentage;
    private String equipmentStatus;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
