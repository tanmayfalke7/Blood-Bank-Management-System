package org.backend.bbms.DTO.storage;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StorageAssignmentDTO {
    
    @NotNull(message = "Item ID is required")
    private Long itemId; // blood_unit_id or component_id
    
    @NotNull(message = "Item type is required")
    private String itemType; // BLOOD_UNIT or COMPONENT
    
    @NotNull(message = "Storage location ID is required")
    private Long storageLocationId;
    
    private String notes;
}
