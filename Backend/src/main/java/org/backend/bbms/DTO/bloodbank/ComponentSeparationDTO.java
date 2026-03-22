package org.backend.bbms.DTO.bloodbank;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComponentSeparationDTO {
    
    @NotNull(message = "Blood unit ID is required")
    private Long bloodUnitId;
    
    @NotNull(message = "Separation date is required")
    private LocalDate separationDate;
    
    @NotNull(message = "Separation time is required")
    private LocalTime separationTime;
    
    @NotEmpty(message = "At least one component must be specified")
    private List<ComponentItem> components;
    
    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ComponentItem {
        
        @NotNull(message = "Component type ID is required")
        private Long componentTypeId;
        
        @NotBlank(message = "Component code is required")
        @Size(max = 50, message = "Component code cannot exceed 50 characters")
        private String componentCode;
        
        @NotNull(message = "Volume is required")
        @Min(value = 1, message = "Volume must be at least 1 ml")
        @Max(value = 5000, message = "Volume cannot exceed 5000 ml")
        private Integer volumeMl;
        
        @Size(max = 500, message = "Notes cannot exceed 500 characters")
        private String notes;
    }
}
