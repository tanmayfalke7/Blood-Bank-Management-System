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
public class FEFORecommendationDTO {
    private Long id;
    private String itemType; // "BLOOD_UNIT" or "COMPONENT"
    private String barcode; // Blood unit barcode or component code
    private String bloodGroup;
    private String rhFactor;
    private String componentType; // null for whole blood
    private LocalDate expiryDate;
    private Integer daysUntilExpiry;
    private Integer priorityScore; // 1=CRITICAL, 2=HIGH, 3=MEDIUM, 4=LOW
    private String priorityLevel; // "CRITICAL", "HIGH", "MEDIUM", "LOW"
    private Integer volumeMl;
    private LocalDate collectionDate;
    private String recommendation; // Human-readable recommendation message
}
