package org.backend.bbms.DTO.bloodbank;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferStatusUpdateDTO {
    
    @NotBlank(message = "Status is required")
    private String status; // PENDING, IN_TRANSIT, RECEIVED, REJECTED
    
    private String notes;
}
