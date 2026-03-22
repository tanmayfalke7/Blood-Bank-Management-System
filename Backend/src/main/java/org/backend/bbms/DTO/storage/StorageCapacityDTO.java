package org.backend.bbms.DTO.storage;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StorageCapacityDTO {
    private Long storageLocationId;
    private String locationCode;
    private String locationName;
    private String locationType;
    private Integer capacityUnits;
    private Integer currentOccupancy;
    private Integer availableCapacity;
    private Double occupancyPercentage;
    private String capacityStatus; // OK, WARNING, CRITICAL
    private List<String> storedItems; // List of barcodes
}
