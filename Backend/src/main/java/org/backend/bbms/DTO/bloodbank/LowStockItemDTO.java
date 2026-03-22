package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LowStockItemDTO {
    private String bloodGroup;
    private String componentType;
    private Long currentStock;
    private Long minimumLevel;
    private Long criticalLevel;
    private String severity; // CRITICAL, WARNING
}
