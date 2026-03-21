package org.backend.bbms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "stock_alerts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long alertId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertType alertType;

    @Enumerated(EnumType.STRING)
    private Donor.BloodGroup bloodGroup;

    @ManyToOne
    @JoinColumn(name = "component_type_id")
    private ComponentType componentType;

    @Column(nullable = false, length = 500)
    private String alertMessage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Severity severity;

    @Column(nullable = false)
    private Boolean isAcknowledged;

    @ManyToOne
    @JoinColumn(name = "acknowledged_by")
    private User acknowledgedBy;

    @Column
    private LocalDateTime acknowledgedAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (isAcknowledged == null) {
            isAcknowledged = false;
        }
    }

    public enum AlertType {
        LOW_STOCK,
        CRITICAL_STOCK,
        EXPIRY_WARNING,
        EXPIRY_CRITICAL,
        TEMP_DEVIATION,
        CAPACITY_WARNING
    }

    public enum Severity {
        INFO,
        WARNING,
        CRITICAL
    }
}
