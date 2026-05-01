package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.backend.bbms.entity.BloodUnit;
import org.backend.bbms.entity.Donor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BloodUnitDTO {
    private Long bloodUnitId;
    private String barcode;
    private Long donorId;
    private String donorName;
    private Donor.BloodGroup bloodGroup;
    private String bloodGroupLabel;
    private BloodUnit.RhFactor rhFactor;
    private Integer volumeMl;
    private LocalDate collectionDate;
    private LocalTime collectionTime;
    private LocalDate expiryDate;
    private BloodUnit.BloodUnitStatus status;
    private String notes;
    private Boolean isWholeBlood;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdByUsername;
    private Integer daysUntilExpiry;
}
