package org.backend.bbms.DTO.storage;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StorageDashboardDTO {
    private Integer totalStorageLocations;
    private Integer operationalLocations;
    private Integer maintenanceLocations;
    private Integer faultyLocations;
    private Integer totalCapacity;
    private Integer totalOccupied;
    private Integer totalAvailable;
    private Double overallOccupancyPercentage;
    private Integer temperatureDeviationsToday;
    private Integer temperatureDeviationsThisWeek;
    private Map<String, Integer> locationsByType;
    private List<TemperatureLogDTO> recentDeviations;
    private List<StorageCapacityDTO> nearCapacityLocations;
}
