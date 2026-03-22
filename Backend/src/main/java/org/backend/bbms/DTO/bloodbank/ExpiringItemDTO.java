package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpiringItemDTO {
    private String itemType; // BLOOD_UNIT or COMPONENT
    private Long itemId;
    private String code; // barcode or component code
    private String bloodGroup;
    private String componentType;
    private LocalDate expiryDate;
    private Integer daysUntilExpiry;
    private String severity; // CRITICAL (1-2 days), WARNING (3-7 days), NOTICE (8-14 days)
}
