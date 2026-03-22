package org.backend.bbms.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "storage_locations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StorageLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "storage_location_id")
    private Long storageLocationId;

    @Column(name = "location_code", unique = true, nullable = false, length = 50)
    private String locationCode;

    @Column(name = "location_name", nullable = false, length = 100)
    private String locationName;

    @Enumerated(EnumType.STRING)
    @Column(name = "location_type", nullable = false)
    private LocationType locationType;

    @Column(name = "temperature_min", nullable = false, precision = 5, scale = 2)
    private BigDecimal temperatureMin;

    @Column(name = "temperature_max", nullable = false, precision = 5, scale = 2)
    private BigDecimal temperatureMax;

    @Column(name = "capacity_units", nullable = false)
    private Integer capacityUnits;

    @Column(name = "current_occupancy", nullable = false)
    private Integer currentOccupancy = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "equipment_status")
    private EquipmentStatus equipmentStatus = EquipmentStatus.OPERATIONAL;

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
    public enum LocationType {
        REFRIGERATOR,       // 2-6°C for whole blood, PRBC
        FREEZER,            // -18°C or below for FFP, Cryoprecipitate
        ROOM_TEMP,          // 20-24°C (rarely used)
        PLATELET_INCUBATOR  // 20-24°C with agitation for platelets
    }

    public enum EquipmentStatus {
        OPERATIONAL,
        MAINTENANCE,
        FAULTY
    }

    // Helper methods
    public Integer getAvailableCapacity() {
        return capacityUnits - currentOccupancy;
    }

    public Double getOccupancyPercentage() {
        if (capacityUnits == 0) return 0.0;
        return (currentOccupancy.doubleValue() / capacityUnits.doubleValue()) * 100.0;
    }

    public boolean hasCapacity() {
        return currentOccupancy < capacityUnits;
    }

    public boolean isOperational() {
        return equipmentStatus == EquipmentStatus.OPERATIONAL;
    }

    public void incrementOccupancy() {
        if (currentOccupancy < capacityUnits) {
            currentOccupancy++;
        }
    }

    public void decrementOccupancy() {
        if (currentOccupancy > 0) {
            currentOccupancy--;
        }
    }
}
