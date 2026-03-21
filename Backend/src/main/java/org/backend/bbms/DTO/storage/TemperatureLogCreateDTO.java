package org.backend.bbms.DTO.storage;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TemperatureLogCreateDTO {
    
    @NotNull(message = "Storage location ID is required")
    private Long storageLocationId;
    
    @NotNull(message = "Recorded temperature is required")
    private BigDecimal recordedTemperature;
    
    private String notes;
}
