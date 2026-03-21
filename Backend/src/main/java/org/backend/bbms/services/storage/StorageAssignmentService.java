package org.backend.bbms.services.storage;

import org.backend.bbms.DTO.storage.StorageAssignmentDTO;
import org.backend.bbms.DTO.storage.StorageLocationDTO;

import java.util.List;

public interface StorageAssignmentService {
    
    void assignToStorage(StorageAssignmentDTO dto);
    
    void removeFromStorage(Long itemId, String itemType);
    
    List<String> getItemsInStorage(Long locationId);
    
    StorageLocationDTO recommendStorageLocation(String componentType, String bloodGroup);
    
    boolean validateStorageAssignment(Long locationId, String componentType);
    
    void moveToStorage(Long itemId, String itemType, Long newLocationId);
    
    StorageLocationDTO getStorageForItem(Long itemId, String itemType);
    
    boolean checkCapacityAvailable(Long locationId);
}
