package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferItemDTO {
    private Long transferItemId;
    private Long bloodUnitId;
    private String bloodUnitBarcode;
    private Long componentId;
    private String componentCode;
    private String bloodGroup;
    private String componentType;
    private Integer quantity;
    private String conditionOnReceipt;
    private String notes;
}
