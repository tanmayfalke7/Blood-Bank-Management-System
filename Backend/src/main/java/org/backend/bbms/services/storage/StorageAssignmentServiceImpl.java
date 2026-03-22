package org.backend.bbms.services.storage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.storage.StorageAssignmentDTO;
import org.backend.bbms.DTO.storage.StorageLocationDTO;
import org.backend.bbms.entity.BloodComponent;
import org.backend.bbms.entity.BloodUnit;
import org.backend.bbms.entity.StorageLocation;
import org.backend.bbms.exception.ResourceNotFoundException;
import org.backend.bbms.repositories.BloodComponentRepository;
import org.backend.bbms.repositories.BloodUnitRepository;
import org.backend.bbms.repositories.StorageLocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class StorageAssignmentServiceImpl implements StorageAssignmentService {

    private final StorageLocationRepository storageLocationRepository;
    private final BloodUnitRepository bloodUnitRepository;
    private final BloodComponentRepository bloodComponentRepository;
    private final StorageLocationService storageLocationService;

    @Override
    @Transactional
    public void assignToStorage(StorageAssignmentDTO dto) {
        log.info("Assigning {} {} to storage location {}", dto.getItemType(), dto.getItemId(), dto.getStorageLocationId());
        
        StorageLocation location = storageLocationRepository.findById(dto.getStorageLocationId())
            .orElseThrow(() -> new ResourceNotFoundException("Storage location not found with id: " + dto.getStorageLocationId()));
        
        // Validate equipment status
        if (!location.isOperational()) {
            throw new IllegalStateException("Storage location is not operational: " + location.getEquipmentStatus());
        }
        
        // Check capacity
        if (!location.hasCapacity()) {
            throw new IllegalStateException("Storage location is at full capacity");
        }
        
        if ("BLOOD_UNIT".equals(dto.getItemType())) {
            BloodUnit unit = bloodUnitRepository.findById(dto.getItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Blood unit not found with id: " + dto.getItemId()));
            
            // Validate temperature compatibility
            if (!isTemperatureCompatibleForBloodUnit(unit, location)) {
                throw new IllegalArgumentException("Storage location temperature not compatible with blood unit type");
            }
            
            // Remove from old location if exists
            if (unit.getStorageLocation() != null) {
                storageLocationService.decrementOccupancy(unit.getStorageLocation().getStorageLocationId());
            }
            
            unit.setStorageLocation(location);
            bloodUnitRepository.save(unit);
            storageLocationService.incrementOccupancy(location.getStorageLocationId());
            
            log.info("Blood unit {} assigned to storage location {}", unit.getBarcode(), location.getLocationCode());
            
        } else if ("COMPONENT".equals(dto.getItemType())) {
            BloodComponent component = bloodComponentRepository.findById(dto.getItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Blood component not found with id: " + dto.getItemId()));
            
            // Validate temperature compatibility
            if (!isTemperatureCompatibleForComponent(component, location)) {
                throw new IllegalArgumentException("Storage location temperature not compatible with component type");
            }
            
            // Remove from old location if exists
            if (component.getStorageLocation() != null) {
                storageLocationService.decrementOccupancy(component.getStorageLocation().getStorageLocationId());
            }
            
            component.setStorageLocation(location);
            bloodComponentRepository.save(component);
            storageLocationService.incrementOccupancy(location.getStorageLocationId());
            
            log.info("Blood component {} assigned to storage location {}", component.getComponentCode(), location.getLocationCode());
            
        } else {
            throw new IllegalArgumentException("Invalid item type: " + dto.getItemType());
        }
    }

    @Override
    @Transactional
    public void removeFromStorage(Long itemId, String itemType) {
        log.info("Removing {} {} from storage", itemType, itemId);
        
        if ("BLOOD_UNIT".equals(itemType)) {
            BloodUnit unit = bloodUnitRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Blood unit not found with id: " + itemId));
            
            if (unit.getStorageLocation() != null) {
                storageLocationService.decrementOccupancy(unit.getStorageLocation().getStorageLocationId());
                unit.setStorageLocation(null);
                bloodUnitRepository.save(unit);
                log.info("Blood unit {} removed from storage", unit.getBarcode());
            }
            
        } else if ("COMPONENT".equals(itemType)) {
            BloodComponent component = bloodComponentRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Blood component not found with id: " + itemId));
            
            if (component.getStorageLocation() != null) {
                storageLocationService.decrementOccupancy(component.getStorageLocation().getStorageLocationId());
                component.setStorageLocation(null);
                bloodComponentRepository.save(component);
                log.info("Blood component {} removed from storage", component.getComponentCode());
            }
            
        } else {
            throw new IllegalArgumentException("Invalid item type: " + itemType);
        }
    }

    @Override
    public List<String> getItemsInStorage(Long locationId) {
        log.debug("Fetching items in storage location: {}", locationId);
        
        StorageLocation location = storageLocationRepository.findById(locationId)
            .orElseThrow(() -> new ResourceNotFoundException("Storage location not found with id: " + locationId));
        
        List<String> items = new ArrayList<>();
        
        // Get blood units in this location
        List<BloodUnit> units = bloodUnitRepository.findAll().stream()
            .filter(u -> u.getStorageLocation() != null && 
                        u.getStorageLocation().getStorageLocationId().equals(locationId))
            .toList();
        
        for (BloodUnit unit : units) {
            items.add("UNIT: " + unit.getBarcode());
        }
        
        // Get components in this location
        List<BloodComponent> components = bloodComponentRepository.findAll().stream()
            .filter(c -> c.getStorageLocation() != null && 
                        c.getStorageLocation().getStorageLocationId().equals(locationId))
            .toList();
        
        for (BloodComponent component : components) {
            items.add("COMPONENT: " + component.getComponentCode());
        }
        
        return items;
    }

    @Override
    public StorageLocationDTO recommendStorageLocation(String componentType, String bloodGroup) {
        log.debug("Recommending storage location for component type: {}", componentType);
        
        StorageLocation.LocationType recommendedType;
        
        // Determine recommended storage type based on component
        if ("WHOLE_BLOOD".equals(componentType) || "PRBC".equals(componentType) || 
            "Packed Red Blood Cells (PRBC)".equals(componentType)) {
            recommendedType = StorageLocation.LocationType.REFRIGERATOR; // 2-6°C
        } else if ("FFP".equals(componentType) || "CRYO".equals(componentType) ||
                   "Fresh Frozen Plasma (FFP)".equals(componentType) || 
                   "Cryoprecipitate".equals(componentType)) {
            recommendedType = StorageLocation.LocationType.FREEZER; // -18°C or below
        } else if ("PLATELETS".equals(componentType) || "Platelet Concentrate".equals(componentType)) {
            recommendedType = StorageLocation.LocationType.PLATELET_INCUBATOR; // 20-24°C
        } else {
            recommendedType = StorageLocation.LocationType.REFRIGERATOR; // Default
        }
        
        // Find available location of recommended type
        List<StorageLocation> availableLocations = storageLocationRepository
            .findAvailableLocationsByType(recommendedType);
        
        if (availableLocations.isEmpty()) {
            throw new ResourceNotFoundException("No available storage location found for type: " + recommendedType);
        }
        
        // Return location with most available capacity
        StorageLocation recommended = availableLocations.get(0);
        
        return convertToDTO(recommended);
    }

    @Override
    public boolean validateStorageAssignment(Long locationId, String componentType) {
        log.debug("Validating storage assignment for location {} and component type {}", locationId, componentType);
        
        StorageLocation location = storageLocationRepository.findById(locationId)
            .orElseThrow(() -> new ResourceNotFoundException("Storage location not found with id: " + locationId));
        
        // Check equipment status
        if (!location.isOperational()) {
            return false;
        }
        
        // Check capacity
        if (!location.hasCapacity()) {
            return false;
        }
        
        // Check temperature compatibility
        StorageLocation.LocationType requiredType;
        if ("WHOLE_BLOOD".equals(componentType) || "PRBC".equals(componentType)) {
            requiredType = StorageLocation.LocationType.REFRIGERATOR;
        } else if ("FFP".equals(componentType) || "CRYO".equals(componentType)) {
            requiredType = StorageLocation.LocationType.FREEZER;
        } else if ("PLATELETS".equals(componentType)) {
            requiredType = StorageLocation.LocationType.PLATELET_INCUBATOR;
        } else {
            return true; // Unknown type, allow assignment
        }
        
        return location.getLocationType() == requiredType;
    }

    @Override
    @Transactional
    public void moveToStorage(Long itemId, String itemType, Long newLocationId) {
        log.info("Moving {} {} to new storage location {}", itemType, itemId, newLocationId);
        
        // Remove from current location and assign to new location
        StorageAssignmentDTO dto = new StorageAssignmentDTO();
        dto.setItemId(itemId);
        dto.setItemType(itemType);
        dto.setStorageLocationId(newLocationId);
        
        assignToStorage(dto);
    }

    @Override
    public StorageLocationDTO getStorageForItem(Long itemId, String itemType) {
        log.debug("Fetching storage location for {} {}", itemType, itemId);
        
        StorageLocation location = null;
        
        if ("BLOOD_UNIT".equals(itemType)) {
            BloodUnit unit = bloodUnitRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Blood unit not found with id: " + itemId));
            location = unit.getStorageLocation();
        } else if ("COMPONENT".equals(itemType)) {
            BloodComponent component = bloodComponentRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Blood component not found with id: " + itemId));
            location = component.getStorageLocation();
        }
        
        if (location == null) {
            throw new ResourceNotFoundException("Item is not assigned to any storage location");
        }
        
        return convertToDTO(location);
    }

    @Override
    public boolean checkCapacityAvailable(Long locationId) {
        log.debug("Checking capacity for location: {}", locationId);
        
        StorageLocation location = storageLocationRepository.findById(locationId)
            .orElseThrow(() -> new ResourceNotFoundException("Storage location not found with id: " + locationId));
        
        return location.hasCapacity();
    }

    // Helper methods
    
    private boolean isTemperatureCompatibleForBloodUnit(BloodUnit unit, StorageLocation location) {
        // Whole blood and PRBC need refrigeration (2-6°C)
        return location.getLocationType() == StorageLocation.LocationType.REFRIGERATOR;
    }
    
    private boolean isTemperatureCompatibleForComponent(BloodComponent component, StorageLocation location) {
        String componentName = component.getComponentType().getName();
        
        if (componentName.contains("PRBC") || componentName.contains("Red Blood")) {
            return location.getLocationType() == StorageLocation.LocationType.REFRIGERATOR;
        } else if (componentName.contains("FFP") || componentName.contains("Plasma") || 
                   componentName.contains("Cryo")) {
            return location.getLocationType() == StorageLocation.LocationType.FREEZER;
        } else if (componentName.contains("Platelet")) {
            return location.getLocationType() == StorageLocation.LocationType.PLATELET_INCUBATOR;
        }
        
        return true; // Unknown type, allow assignment
    }
    
    private StorageLocationDTO convertToDTO(StorageLocation location) {
        return StorageLocationDTO.builder()
            .storageLocationId(location.getStorageLocationId())
            .locationCode(location.getLocationCode())
            .locationName(location.getLocationName())
            .locationType(location.getLocationType().name())
            .temperatureMin(location.getTemperatureMin())
            .temperatureMax(location.getTemperatureMax())
            .capacityUnits(location.getCapacityUnits())
            .currentOccupancy(location.getCurrentOccupancy())
            .availableCapacity(location.getAvailableCapacity())
            .occupancyPercentage(location.getOccupancyPercentage())
            .equipmentStatus(location.getEquipmentStatus().name())
            .notes(location.getNotes())
            .createdAt(location.getCreatedAt())
            .updatedAt(location.getUpdatedAt())
            .build();
    }
}
