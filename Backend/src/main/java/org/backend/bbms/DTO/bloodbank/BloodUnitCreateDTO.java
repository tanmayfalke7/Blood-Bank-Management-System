package org.backend.bbms.DTO.bloodbank;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.backend.bbms.entity.BloodUnit;
import org.backend.bbms.entity.Donor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BloodUnitCreateDTO {

    @NotBlank(message = "Barcode is required")
    @Size(max = 50, message = "Barcode must not exceed 50 characters")
    private String barcode;

    @NotNull(message = "Donor ID is required")
    private Long donorId;

    @NotNull(message = "Blood group is required")
    private Donor.BloodGroup bloodGroup;

    @NotNull(message = "Rh factor is required")
    private BloodUnit.RhFactor rhFactor;

    @NotNull(message = "Volume is required")
    @Min(value = 1, message = "Volume must be at least 1 ml")
    @Max(value = 1000, message = "Volume must not exceed 1000 ml")
    private Integer volumeMl;

    @NotNull(message = "Collection date is required")
    @PastOrPresent(message = "Collection date cannot be in the future")
    private LocalDate collectionDate;

    @NotNull(message = "Collection time is required")
    private LocalTime collectionTime;

    @NotNull(message = "Expiry date is required")
    @Future(message = "Expiry date must be in the future")
    private LocalDate expiryDate;

    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;

    private Boolean isWholeBlood;
}
