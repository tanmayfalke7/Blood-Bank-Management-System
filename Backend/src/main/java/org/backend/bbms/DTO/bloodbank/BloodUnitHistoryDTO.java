package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.backend.bbms.entity.BloodUnit;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BloodUnitHistoryDTO {
    private Long historyId;
    private Long bloodUnitId;
    private String barcode;
    private BloodUnit.BloodUnitStatus statusFrom;
    private BloodUnit.BloodUnitStatus statusTo;
    private LocalDateTime changedAt;
    private String changedByUsername;
    private String notes;
}
