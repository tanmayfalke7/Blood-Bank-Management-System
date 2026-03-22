package org.backend.bbms.services.storage;

import org.backend.bbms.DTO.storage.StorageLocationCreateDTO;
import org.backend.bbms.DTO.storage.StorageLocationDTO;
import org.backend.bbms.DTO.storage.StorageDashboardDTO;
import org.backend.bbms.entity.StorageLocation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface StorageLocationService {
    
    StorageLocationDTO createStorageLocation(StorageLocationCreateDTO dto);
    
    StorageLocationDTO updateStorageLocation(Long id, StorageLocationCreateDTO dto);
    
    void deleteStorageLocation(Long id);
    
    StorageLocationDTO getStorageLocationById(Long id);
    
    Page<StorageLocationDTO> getAllStorageLocations(Pageable pageable);
    
    List<StorageLocationDTO> getStorageLocationsByType(String locationType);
    
    List<StorageLocationDTO> getStorageLocationsByStatus(String equipmentStatus);
    
    StorageLocationDTO updateEquipmentStatus(Long id, String equipmentStatus);
    
    StorageDashboardDTO getStorageDashboard();
    
    Integer getAvailableCapacity(Long id);
    
    void incrementOccupancy(Long id);
    
    void decrementOccupancy(Long id);
}
