package org.backend.bbms.DTO.bloodbank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.backend.bbms.entity.Donor;
import org.backend.bbms.entity.StockAlert;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockAlertDTO {
    private Long alertId;
    private StockAlert.AlertType alertType;
    private Donor.BloodGroup bloodGroup;
    private Long componentTypeId;
    private String componentTypeName;
    private String alertMessage;
    private StockAlert.Severity severity;
    private Boolean isAcknowledged;
    private Long acknowledgedBy;
    private String acknowledgedByUsername;
    private LocalDateTime acknowledgedAt;
    private LocalDateTime createdAt;
}
