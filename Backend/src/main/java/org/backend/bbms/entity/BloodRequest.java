package org.backend.bbms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "blood_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BloodRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long requestId;

    @ManyToOne
    @JoinColumn(name = "hospital_id")
    private Hospital hospital;

    private String bloodGroup;
    private int unitsRequested;
    private String componentType;
    private String urgency;

    @Column(length = 1000)
    private String notes;

    @Column(length = 500)
    private String rejectionReason;

    private String status;
    // PENDING, APPROVED, REJECTED, COMPLETED

    private LocalDateTime requestDate;
}
