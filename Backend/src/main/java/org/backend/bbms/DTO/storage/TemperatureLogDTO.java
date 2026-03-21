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
public class TemperatureLogDTO {
    private Long tempLogId;
    private Long storageLocationId;
    private String locationCode;
    private String locationName;
    private BigDecimal recordedTemperature;
    private LocalDateTime recordedAt;
    private Long recordedBy;
    private String recordedByUsername;
    private Boolean isDeviation;
    private String deviationType;
    private String notes;
    private LocalDateTime createdAt;
}
