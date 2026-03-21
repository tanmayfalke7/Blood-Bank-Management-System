package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BloodTransferDTO {
    private Long transferId;
    private String transferType;
    private String sourceBloodBank;
    private String destinationBloodBank;
    private LocalDate transferDate;
    private LocalTime transferTime;
    private String status;
    private LocalDate receivedDate;
    private String receivedByName;
    private String transportConditions;
    private String notes;
    private List<TransferItemDTO> transferItems;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
