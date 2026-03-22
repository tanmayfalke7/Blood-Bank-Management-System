package org.backend.bbms.DTO.bloodbank;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.backend.bbms.entity.Donor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockThresholdDTO {
    private Long thresholdId;
    
    @NotNull(message = "Blood group is required")
    private Donor.BloodGroup bloodGroup;
    
    private Long componentTypeId;
    private String componentTypeName;
    
    @NotNull(message = "Minimum units is required")
    @Min(value = 0, message = "Minimum units must be non-negative")
    private Integer minimumUnits;
    
    @NotNull(message = "Critical units is required")
    @Min(value = 0, message = "Critical units must be non-negative")
    private Integer criticalUnits;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
