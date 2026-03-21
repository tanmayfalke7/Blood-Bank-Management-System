package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.backend.bbms.entity.BloodComponent;
import org.backend.bbms.entity.BloodUnit;
import org.backend.bbms.entity.Donor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BloodComponentDTO {
    private Long componentId;
    private Long bloodUnitId;
    private String bloodUnitBarcode;
    private Long componentTypeId;
    private String componentTypeName;
    private String componentCode;
    private Donor.BloodGroup bloodGroup;
    private BloodUnit.RhFactor rhFactor;
    private Integer volumeMl;
    private LocalDate separationDate;
    private LocalTime separationTime;
    private LocalDate expiryDate;
    private BloodComponent.ComponentStatus status;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdByUsername;
    private Integer daysUntilExpiry;
}
