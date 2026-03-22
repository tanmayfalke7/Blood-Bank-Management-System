package org.backend.bbms.DTO.bloodbank;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferReceiveDTO {
    
    @NotNull(message = "Received date is required")
    private LocalDate receivedDate;
    
    @NotEmpty(message = "At least one item condition is required")
    private List<TransferItemConditionDTO> itemConditions;
    
    private String notes;
}
