package org.backend.bbms.DTO.bloodbank;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BloodUnitUpdateDTO {

    @Min(value = 1, message = "Volume must be at least 1 ml")
    @Max(value = 1000, message = "Volume must not exceed 1000 ml")
    private Integer volumeMl;

    private LocalDate expiryDate;

    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;
}
