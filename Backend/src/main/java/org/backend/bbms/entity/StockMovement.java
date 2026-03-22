package org.backend.bbms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "stock_movements")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long movementId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MovementType movementType;

    @ManyToOne
    @JoinColumn(name = "blood_unit_id")
    private BloodUnit bloodUnit;

    @ManyToOne
    @JoinColumn(name = "component_id")
    private BloodComponent component;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private LocalDate movementDate;

    @Column(nullable = false)
    private LocalTime movementTime;

    @Column(nullable = false, length = 500)
    private String reason;

    @Column(length = 100)
    private String referenceId;

    @ManyToOne
    @JoinColumn(name = "performed_by", nullable = false)
    private User performedBy;

    @Column(length = 500)
    private String notes;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum MovementType {
        IN,
        OUT,
        ISSUE,
        ADJUSTMENT,
        TRANSFER_IN,
        TRANSFER_OUT
    }
}
