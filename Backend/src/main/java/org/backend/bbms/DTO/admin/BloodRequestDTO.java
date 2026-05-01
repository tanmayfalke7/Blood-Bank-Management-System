package org.backend.bbms.DTO.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BloodRequestDTO {
    private Long requestId;
    private Long hospitalId;
    private String hospitalName;
    private String bloodGroup;
    private int unitsRequested;
    private String componentType;
    private String urgency;
    private String notes;
    private String rejectionReason;
    private String status;
    private LocalDateTime requestDate;
}
