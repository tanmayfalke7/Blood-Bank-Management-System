package org.backend.bbms.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.backend.bbms.entity.Appointment;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentDTO {
    private Long appointmentId;
    private Long donorId;
    private String donorName;
    private LocalDate preferredDate;
    private Appointment.TimeSlot timeSlot;
    private String location;
    private String notes;
    private Appointment.AppointmentStatus status;
    private LocalDateTime createdAt;
}
