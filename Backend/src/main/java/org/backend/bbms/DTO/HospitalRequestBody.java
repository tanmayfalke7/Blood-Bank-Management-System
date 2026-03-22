package org.backend.bbms.DTO;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Hospital Blood Request DTO
 * Used when hospital requests blood units
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HospitalRequestBody {
    
    @NotNull(message = "Hospital ID is required")
    private Long hospitalId;
    
    @NotBlank(message = "Blood group is required")
    private String bloodGroup;
    
    @NotNull(message = "Units requested is required")
    @Min(value = 1, message = "At least 1 unit must be requested")
    private Integer units;
    
    private String componentType; // Optional: specific component type (e.g., "WHOLE_BLOOD", "RBC", "PLASMA")
    
    private String urgency; // Optional: "ROUTINE", "URGENT", "EMERGENCY"
    
    private String notes; // Optional: additional notes
}
