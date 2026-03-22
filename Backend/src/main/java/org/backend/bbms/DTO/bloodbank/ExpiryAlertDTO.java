package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpiryAlertDTO {
    private Long id;
    private String itemType; // "BLOOD_UNIT" or "COMPONENT"
    private Long itemId;
    private String barcode; // Blood unit barcode or component code
    private String bloodGroup;
    private String componentType; // null for whole blood
    private LocalDate expiryDate;
    private Integer daysUntilExpiry;
    private String priority; // "CRITICAL", "HIGH", "MEDIUM", "LOW"
    private String status;
    private Integer volumeMl;
    private String storageLocation;
}
