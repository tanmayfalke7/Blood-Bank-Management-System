package org.backend.bbms.DTO.bloodbank;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComponentTypeCreateDTO {
    
    @NotBlank(message = "Component type name is required")
    @Size(max = 100, message = "Name cannot exceed 100 characters")
    private String name;
    
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;
    
    @NotNull(message = "Minimum storage temperature is required")
    @DecimalMin(value = "-50.00", message = "Minimum temperature cannot be less than -50°C")
    @DecimalMax(value = "50.00", message = "Minimum temperature cannot exceed 50°C")
    private BigDecimal storageTempMin;
    
    @NotNull(message = "Maximum storage temperature is required")
    @DecimalMin(value = "-50.00", message = "Maximum temperature cannot be less than -50°C")
    @DecimalMax(value = "50.00", message = "Maximum temperature cannot exceed 50°C")
    private BigDecimal storageTempMax;
    
    @NotNull(message = "Default expiry days is required")
    @Min(value = 1, message = "Expiry days must be at least 1")
    @Max(value = 3650, message = "Expiry days cannot exceed 3650 (10 years)")
    private Integer defaultExpiryDays;
    
    @Size(max = 500, message = "Storage requirements cannot exceed 500 characters")
    private String storageRequirements;
    
    private Boolean isActive;
}
