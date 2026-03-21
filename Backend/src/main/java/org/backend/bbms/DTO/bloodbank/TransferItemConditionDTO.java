package org.backend.bbms.DTO.bloodbank;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferItemConditionDTO {
    
    @NotNull(message = "Transfer item ID is required")
    private Long transferItemId;
    
    private String conditionOnReceipt; // e.g., "Good", "Damaged", "Temperature deviation"
    private String notes;
}
