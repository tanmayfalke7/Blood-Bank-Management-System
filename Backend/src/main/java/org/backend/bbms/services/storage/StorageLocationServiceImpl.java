package org.backend.bbms.services.storage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.storage.*;
import org.backend.bbms.entity.StorageLocation;
import org.backend.bbms.exception.ResourceNotFoundException;
import org.backend.bbms.repositories.StorageLocationRepository;
import org.backend.bbms.repositories.TemperatureLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class StorageLocationServiceImpl implements StorageLocationService {

    private final StorageLocationRepository storageLocationRepository;
    private final TemperatureLogRepository temperatureLogRepository;

    @Override
    @Transactional
    public StorageLocationDTO createStorageLocation(StorageLocationCreateDTO dto) {
        log.info("Creating storage location: {}", dto.getLocationCode());
        
        // Check if location code already exists
        if (storageLocationRepository.existsByLocationCode(dto.getLocationCode())) {
            throw new IllegalArgumentException("Location code already exists: " + dto.getLocationCode());
        }
        
        // Validate temperature range
        if (dto.getTemperatureMin().compareTo(dto.getTemperatureMax()) >= 0) {
            throw new IllegalArgumentException("Minimum temperature must be less than maximum temperature");
        }
        
        StorageLocation location = new StorageLocation();
        location.setLocationCode(dto.getLocationCode());
        location.setLocationName(dto.getLocationName());
        location.setLocationType(StorageLocation.LocationType.valueOf(dto.getLocationType()));
        location.setTemperatureMin(dto.getTemperatureMin());
        location.setTemperatureMax(dto.getTemperatureMax());
        location.setCapacityUnits(dto.getCapacityUnits());
        location.setCurrentOccupancy(0);
        location.setEquipmentStatus(StorageLocation.EquipmentStatus.OPERATIONAL);
        location.setNotes(dto.getNotes());
        
        StorageLocation saved = storageLocationRepository.save(location);
        log.info("Storage location created successfully: {}", saved.getLocationCode());
        
        return convertToDTO(saved);
    }

    @Override
    @Transactional
    public StorageLocationDTO updateStorageLocation(Long id, StorageLocationCreateDTO dto) {
        log.info("Updating storage location: {}", id);
        
        StorageLocation location = storageLocationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Storage location not found with id: " + id));
        
        // Check if location code is being changed and if it already exists
        if (!location.getLocationCode().equals(dto.getLocationCode()) &&
            storageLocationRepository.existsByLocationCode(dto.getLocationCode())) {
            throw new IllegalArgumentException("Location code already exists: " + dto.getLocationCode());
        }
        
        // Validate temperature range
        if (dto.getTemperatureMin().compareTo(dto.getTemperatureMax()) >= 0) {
            throw new IllegalArgumentException("Minimum temperature must be less than maximum temperature");
        }
        
        location.setLocationCode(dto.getLocationCode());
        location.setLocationName(dto.getLocationName());
        location.setLocationType(StorageLocation.LocationType.valueOf(dto.getLocationType()));
        location.setTemperatureMin(dto.getTemperatureMin());
        location.setTemperatureMax(dto.getTemperatureMax());
        location.setCapacityUnits(dto.getCapacityUnits());
        location.setNotes(dto.getNotes());
        
        StorageLocation updated = storageLocationRepository.save(location);
        log.info("Storage location updated successfully: {}", updated.getLocationCode());
        
        return convertToDTO(updated);
    }

    @Override
    @Transactional
    public void deleteStorageLocation(Long id) {
        log.info("Deleting storage location: {}", id);
        
        StorageLocation location = storageLocationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Storage location not found with id: " + id));
        
        // Check if location has items stored
        if (location.getCurrentOccupancy() > 0) {
            throw new IllegalStateException("Cannot delete storage location with items stored. Current occupancy: " + 
                                          location.getCurrentOccupancy());
        }
        
        storageLocationRepository.delete(location);
        log.info("Storage location deleted successfully: {}", id);
    }

    @Override
    public StorageLocationDTO getStorageLocationById(Long id) {
        log.debug("Fetching storage location: {}", id);
        
        StorageLocation location = storageLocationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Storage location not found with id: " + id));
        
        return convertToDTO(location);
    }

    @Override
    public Page<StorageLocationDTO> getAllStorageLocations(Pageable pageable) {
        log.debug("Fetching all storage locations");
        
        return storageLocationRepository.findAll(pageable)
            .map(this::convertToDTO);
    }

    @Override
    public List<StorageLocationDTO> getStorageLocationsByType(String locationType) {
        log.debug("Fetching storage locations by type: {}", locationType);
        
        StorageLocation.LocationType type = StorageLocation.LocationType.valueOf(locationType);
        return storageLocationRepository.findByLocationType(type).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Override
    public List<StorageLocationDTO> getStorageLocationsByStatus(String equipmentStatus) {
        log.debug("Fetching storage locations by status: {}", equipmentStatus);
        
        StorageLocation.EquipmentStatus status = StorageLocation.EquipmentStatus.valueOf(equipmentStatus);
        return storageLocationRepository.findByEquipmentStatus(status).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public StorageLocationDTO updateEquipmentStatus(Long id, String equipmentStatus) {
        log.info("Updating equipment status for location {}: {}", id, equipmentStatus);
        
        StorageLocation location = storageLocationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Storage location not found with id: " + id));
        
        StorageLocation.EquipmentStatus status = StorageLocation.EquipmentStatus.valueOf(equipmentStatus);
        location.setEquipmentStatus(status);
        
        StorageLocation updated = storageLocationRepository.save(location);
        log.info("Equipment status updated successfully for location: {}", id);
        
        return convertToDTO(updated);
    }

    @Override
    public StorageDashboardDTO getStorageDashboard() {
        log.debug("Fetching storage dashboard");
        
        List<StorageLocation> allLocations = storageLocationRepository.findAll();
        
        // Count by status
        long operational = storageLocationRepository.countByEquipmentStatus(StorageLocation.EquipmentStatus.OPERATIONAL);
        long maintenance = storageLocationRepository.countByEquipmentStatus(StorageLocation.EquipmentStatus.MAINTENANCE);
        long faulty = storageLocationRepository.countByEquipmentStatus(StorageLocation.EquipmentStatus.FAULTY);
        
        // Calculate capacity
        Integer totalCapacity = storageLocationRepository.getTotalCapacity();
        Integer totalOccupied = storageLocationRepository.getTotalOccupancy();
        
        if (totalCapacity == null) totalCapacity = 0;
        if (totalOccupied == null) totalOccupied = 0;
        
        Integer totalAvailable = totalCapacity - totalOccupied;
        Double overallOccupancy = totalCapacity > 0 ? (totalOccupied.doubleValue() / totalCapacity.doubleValue()) * 100.0 : 0.0;
        
        // Temperature deviations
        LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
        
        long deviationsToday = temperatureLogRepository.countDeviationsSince(today);
        long deviationsWeek = temperatureLogRepository.countDeviationsSince(weekAgo);
        
        // Group by type
        Map<String, Integer> locationsByType = new HashMap<>();
        for (StorageLocation.LocationType type : StorageLocation.LocationType.values()) {
            long count = allLocations.stream()
                .filter(loc -> loc.getLocationType() == type)
                .count();
            locationsByType.put(type.name(), (int) count);
        }
        
        // Recent deviations (last 10)
        List<TemperatureLogDTO> recentDeviations = temperatureLogRepository
            .findByIsDeviationTrueOrderByRecordedAtDesc()
            .stream()
            .limit(10)
            .map(this::convertTempLogToDTO)
            .collect(Collectors.toList());
        
        // Near capacity locations (>75%)
        List<StorageCapacityDTO> nearCapacity = storageLocationRepository
            .findLocationsNearCapacity(75.0)
            .stream()
            .limit(10)
            .map(this::convertToCapacityDTO)
            .collect(Collectors.toList());
        
        return StorageDashboardDTO.builder()
            .totalStorageLocations(allLocations.size())
            .operationalLocations((int) operational)
            .maintenanceLocations((int) maintenance)
            .faultyLocations((int) faulty)
            .totalCapacity(totalCapacity)
            .totalOccupied(totalOccupied)
            .totalAvailable(totalAvailable)
            .overallOccupancyPercentage(overallOccupancy)
            .temperatureDeviationsToday((int) deviationsToday)
            .temperatureDeviationsThisWeek((int) deviationsWeek)
            .locationsByType(locationsByType)
            .recentDeviations(recentDeviations)
            .nearCapacityLocations(nearCapacity)
            .build();
    }

    @Override
    public Integer getAvailableCapacity(Long id) {
        log.debug("Fetching available capacity for location: {}", id);
        
        StorageLocation location = storageLocationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Storage location not found with id: " + id));
        
        return location.getAvailableCapacity();
    }

    @Override
    @Transactional
    public void incrementOccupancy(Long id) {
        log.debug("Incrementing occupancy for location: {}", id);
        
        StorageLocation location = storageLocationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Storage location not found with id: " + id));
        
        if (location.getCurrentOccupancy() >= location.getCapacityUnits()) {
            throw new IllegalStateException("Storage location is at full capacity");
        }
        
        location.incrementOccupancy();
        storageLocationRepository.save(location);
        log.debug("Occupancy incremented for location: {}", id);
    }

    @Override
    @Transactional
    public void decrementOccupancy(Long id) {
        log.debug("Decrementing occupancy for location: {}", id);
        
        StorageLocation location = storageLocationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Storage location not found with id: " + id));
        
        if (location.getCurrentOccupancy() <= 0) {
            throw new IllegalStateException("Storage location occupancy is already zero");
        }
        
        location.decrementOccupancy();
        storageLocationRepository.save(location);
        log.debug("Occupancy decremented for location: {}", id);
    }

    // Helper methods
    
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
    
    private StorageCapacityDTO convertToCapacityDTO(StorageLocation location) {
        Double occupancy = location.getOccupancyPercentage();
        String status;
        if (occupancy >= 90) {
            status = "CRITICAL";
        } else if (occupancy >= 75) {
            status = "WARNING";
        } else {
            status = "OK";
        }
        
        return StorageCapacityDTO.builder()
            .storageLocationId(location.getStorageLocationId())
            .locationCode(location.getLocationCode())
            .locationName(location.getLocationName())
            .locationType(location.getLocationType().name())
            .capacityUnits(location.getCapacityUnits())
            .currentOccupancy(location.getCurrentOccupancy())
            .availableCapacity(location.getAvailableCapacity())
            .occupancyPercentage(occupancy)
            .capacityStatus(status)
            .storedItems(List.of()) // Will be populated by StorageAssignmentService
            .build();
    }
    
    private TemperatureLogDTO convertTempLogToDTO(org.backend.bbms.entity.TemperatureLog log) {
        return TemperatureLogDTO.builder()
            .tempLogId(log.getTempLogId())
            .storageLocationId(log.getStorageLocation().getStorageLocationId())
            .locationCode(log.getStorageLocation().getLocationCode())
            .locationName(log.getStorageLocation().getLocationName())
            .recordedTemperature(log.getRecordedTemperature())
            .recordedAt(log.getRecordedAt())
            .recordedBy(log.getRecordedBy().getUserId())
            .recordedByUsername(log.getRecordedBy().getUsername())
            .isDeviation(log.getIsDeviation())
            .deviationType(log.getDeviationType().name())
            .notes(log.getNotes())
            .createdAt(log.getCreatedAt())
            .build();
    }
}
