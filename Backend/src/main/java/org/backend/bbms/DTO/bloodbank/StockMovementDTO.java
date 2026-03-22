package org.backend.bbms.DTO.bloodbank;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.backend.bbms.entity.StockMovement;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockMovementDTO {
    private Long movementId;
    
    @NotNull(message = "Movement type is required")
    private StockMovement.MovementType movementType;
    
    private Long bloodUnitId;
    private String bloodUnitBarcode;
    
    private Long componentId;
    private String componentCode;
    
    @NotNull(message = "Quantity is required")
    private Integer quantity;
    
    @NotNull(message = "Movement date is required")
    private LocalDate movementDate;
    
    @NotNull(message = "Movement time is required")
    private LocalTime movementTime;
    
    @NotBlank(message = "Reason is required")
    @Size(max = 500, message = "Reason cannot exceed 500 characters")
    private String reason;
    
    @Size(max = 100, message = "Reference ID cannot exceed 100 characters")
    private String referenceId;
    
    private Long performedBy;
    private String performedByUsername;
    
    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;
    
    private LocalDateTime createdAt;
}
