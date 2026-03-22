package org.backend.bbms.DTO.storage;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StorageLocationCreateDTO {
    
    @NotBlank(message = "Location code is required")
    private String locationCode;
    
    @NotBlank(message = "Location name is required")
    private String locationName;
    
    @NotNull(message = "Location type is required")
    private String locationType;
    
    @NotNull(message = "Minimum temperature is required")
    private BigDecimal temperatureMin;
    
    @NotNull(message = "Maximum temperature is required")
    private BigDecimal temperatureMax;
    
    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer capacityUnits;
    
    private String notes;
}
