package org.backend.bbms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "temperature_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TemperatureLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "temp_log_id")
    private Long tempLogId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "storage_location_id", nullable = false)
    private StorageLocation storageLocation;

    @Column(name = "recorded_temperature", nullable = false, precision = 5, scale = 2)
    private BigDecimal recordedTemperature;

    @Column(name = "recorded_at", nullable = false)
    private LocalDateTime recordedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by", nullable = false)
    private User recordedBy;

    @Column(name = "is_deviation", nullable = false)
    private Boolean isDeviation = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "deviation_type")
    private DeviationType deviationType = DeviationType.NORMAL;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Enum
    public enum DeviationType {
        ABOVE_MAX,
        BELOW_MIN,
        NORMAL
    }

    // Helper method to check and set deviation
    public void checkDeviation(BigDecimal minTemp, BigDecimal maxTemp) {
        if (recordedTemperature.compareTo(minTemp) < 0) {
            this.isDeviation = true;
            this.deviationType = DeviationType.BELOW_MIN;
        } else if (recordedTemperature.compareTo(maxTemp) > 0) {
            this.isDeviation = true;
            this.deviationType = DeviationType.ABOVE_MAX;
        } else {
            this.isDeviation = false;
            this.deviationType = DeviationType.NORMAL;
        }
    }
}
