package org.backend.bbms.DTO.bloodbank;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BloodTransferCreateDTO {
    
    @NotBlank(message = "Transfer type is required")
    private String transferType; // OUTGOING or INCOMING
    
    @NotBlank(message = "Source blood bank is required")
    private String sourceBloodBank;
    
    @NotBlank(message = "Destination blood bank is required")
    private String destinationBloodBank;
    
    @NotNull(message = "Transfer date is required")
    private LocalDate transferDate;
    
    @NotNull(message = "Transfer time is required")
    private LocalTime transferTime;
    
    private String transportConditions;
    private String notes;
    
    @NotEmpty(message = "At least one transfer item is required")
    private List<TransferItemCreateDTO> transferItems;
}
