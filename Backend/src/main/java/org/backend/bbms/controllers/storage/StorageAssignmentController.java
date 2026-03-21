package org.backend.bbms.controllers.storage;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.ApiResponse;
import org.backend.bbms.DTO.storage.StorageAssignmentDTO;
import org.backend.bbms.DTO.storage.StorageLocationDTO;
import org.backend.bbms.services.storage.StorageAssignmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bloodbank/storage")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class StorageAssignmentController {

    private final StorageAssignmentService storageAssignmentService;

    @PostMapping("/assign")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK')")
    public ResponseEntity<ApiResponse<Void>> assignToStorage(@Valid @RequestBody StorageAssignmentDTO dto) {
        log.info("REST request to assign {} {} to storage location {}", 
                 dto.getItemType(), dto.getItemId(), dto.getStorageLocationId());
        
        storageAssignmentService.assignToStorage(dto);
        return ResponseEntity.ok(ApiResponse.success("Item assigned to storage successfully", null));
    }

    @DeleteMapping("/assign")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK')")
    public ResponseEntity<ApiResponse<Void>> removeFromStorage(
            @RequestParam Long itemId,
            @RequestParam String itemType) {
        log.info("REST request to remove {} {} from storage", itemType, itemId);
        
        storageAssignmentService.removeFromStorage(itemId, itemType);
        return ResponseEntity.ok(ApiResponse.success("Item removed from storage successfully", null));
    }

    @GetMapping("/{locationId}/items")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<List<String>>> getItemsInStorage(@PathVariable Long locationId) {
        log.info("REST request to get items in storage location: {}", locationId);
        
        List<String> items = storageAssignmentService.getItemsInStorage(locationId);
        return ResponseEntity.ok(ApiResponse.success("Items retrieved successfully", items));
    }

    @GetMapping("/recommend")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK')")
    public ResponseEntity<ApiResponse<StorageLocationDTO>> recommendStorageLocation(
            @RequestParam String componentType,
            @RequestParam(required = false) String bloodGroup) {
        log.info("REST request to recommend storage location for component type: {}", componentType);
        
        StorageLocationDTO recommended = storageAssignmentService.recommendStorageLocation(componentType, bloodGroup);
        return ResponseEntity.ok(ApiResponse.success("Storage location recommended successfully", recommended));
    }

    @GetMapping("/validate")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK')")
    public ResponseEntity<ApiResponse<Boolean>> validateStorageAssignment(
            @RequestParam Long locationId,
            @RequestParam String componentType) {
        log.info("REST request to validate storage assignment for location {} and component type {}", 
                 locationId, componentType);
        
        boolean isValid = storageAssignmentService.validateStorageAssignment(locationId, componentType);
        return ResponseEntity.ok(ApiResponse.success("Validation completed", isValid));
    }

    @PutMapping("/move")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK')")
    public ResponseEntity<ApiResponse<Void>> moveToStorage(
            @RequestParam Long itemId,
            @RequestParam String itemType,
            @RequestParam Long newLocationId) {
        log.info("REST request to move {} {} to storage location {}", itemType, itemId, newLocationId);
        
        storageAssignmentService.moveToStorage(itemId, itemType, newLocationId);
        return ResponseEntity.ok(ApiResponse.success("Item moved to new storage location successfully", null));
    }

    @GetMapping("/item")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<StorageLocationDTO>> getStorageForItem(
            @RequestParam Long itemId,
            @RequestParam String itemType) {
        log.info("REST request to get storage location for {} {}", itemType, itemId);
        
        StorageLocationDTO location = storageAssignmentService.getStorageForItem(itemId, itemType);
        return ResponseEntity.ok(ApiResponse.success("Storage location retrieved successfully", location));
    }

    @GetMapping("/{locationId}/capacity/check")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<Boolean>> checkCapacityAvailable(@PathVariable Long locationId) {
        log.info("REST request to check capacity for location: {}", locationId);
        
        boolean hasCapacity = storageAssignmentService.checkCapacityAvailable(locationId);
        return ResponseEntity.ok(ApiResponse.success("Capacity check completed", hasCapacity));
    }
}
