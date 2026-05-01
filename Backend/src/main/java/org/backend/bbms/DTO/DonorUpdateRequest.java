package org.backend.bbms.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.backend.bbms.entity.Donor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DonorUpdateRequest {
    private String name;
    private Donor.BloodGroup bloodGroup;
    private Donor.Gender gender;
    private String phone;
    private String address;
    private LocalDate lastDonationDate;
    private LocalDate dateOfBirth;
    private Boolean eligible;
}
