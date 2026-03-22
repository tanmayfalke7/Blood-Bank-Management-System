package org.backend.bbms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "wastage_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WastageRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "wastage_id")
    private Long wastageId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "blood_unit_id")
    private BloodUnit bloodUnit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "component_id")
    private BloodComponent component;

    @Enumerated(EnumType.STRING)
    @Column(name = "wastage_reason", nullable = false)
    private WastageReason wastageReason;

    @Column(name = "wastage_date", nullable = false)
    private LocalDate wastageDate;

    @Column(name = "disposal_method", length = 100)
    private String disposalMethod;

    @Column(name = "disposal_date")
    private LocalDate disposalDate;

    @Column(name = "quantity_ml", nullable = false)
    private Integer quantityMl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disposed_by", nullable = false)
    private User disposedBy;

    @Column(name = "cost_value", precision = 10, scale = 2)
    private BigDecimal costValue;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Enums
    
    public enum WastageReason {
        EXPIRED,
        CONTAMINATED,
        DAMAGED,
        FAILED_TESTING,
        EQUIPMENT_FAILURE,
        TEMPERATURE_DEVIATION,
        OTHER
    }

    // Helper methods
    
    public String getBloodGroup() {
        if (bloodUnit != null) {
            return bloodUnit.getBloodGroup().name();
        } else if (component != null) {
            return component.getBloodGroup().name();
        }
        return null;
    }

    public String getComponentTypeName() {
        if (component != null && component.getComponentType() != null) {
            return component.getComponentType().getName();
        } else if (bloodUnit != null && bloodUnit.getIsWholeBlood()) {
            return "Whole Blood";
        }
        return null;
    }

    public String getReferenceType() {
        if (bloodUnit != null) {
            return "BLOOD_UNIT";
        } else if (component != null) {
            return "COMPONENT";
        }
        return null;
    }

    public Long getReferenceId() {
        if (bloodUnit != null) {
            return bloodUnit.getBloodUnitId();
        } else if (component != null) {
            return component.getComponentId();
        }
        return null;
    }
}
