package org.backend.bbms.DTO.bloodbank;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.backend.bbms.entity.BloodUnit;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BloodUnitStatusUpdateDTO {

    @NotNull(message = "Status is required")
    private BloodUnit.BloodUnitStatus status;

    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;
}
