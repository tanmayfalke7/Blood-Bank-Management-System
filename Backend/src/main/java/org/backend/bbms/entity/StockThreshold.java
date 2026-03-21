package org.backend.bbms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "stock_thresholds")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockThreshold {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long thresholdId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Donor.BloodGroup bloodGroup;

    @ManyToOne
    @JoinColumn(name = "component_type_id")
    private ComponentType componentType;

    @Column(nullable = false)
    private Integer minimumUnits;

    @Column(nullable = false)
    private Integer criticalUnits;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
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
}
