package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.backend.bbms.entity.Donor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComponentInventoryDTO {
    private String componentTypeName;
    private Donor.BloodGroup bloodGroup;
    private Long availableCount;
    private Long reservedCount;
    private Long totalCount;
}
