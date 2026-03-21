package org.backend.bbms.controllers.storage;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.ApiResponse;
import org.backend.bbms.DTO.storage.StorageLocationCreateDTO;
import org.backend.bbms.DTO.storage.StorageLocationDTO;
import org.backend.bbms.DTO.storage.StorageDashboardDTO;
import org.backend.bbms.services.storage.StorageLocationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bloodbank/storage")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class StorageLocationController {

    private final StorageLocationService storageLocationService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK')")
    public ResponseEntity<ApiResponse<StorageLocationDTO>> createStorageLocation(
            @Valid @RequestBody StorageLocationCreateDTO dto) {
        log.info("REST request to create storage location: {}", dto.getLocationCode());
        
        StorageLocationDTO created = storageLocationService.createStorageLocation(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Storage location created successfully", created));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<Page<StorageLocationDTO>>> getAllStorageLocations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "locationCode") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDir) {
        log.info("REST request to get all storage locations");
        
        Sort sort = sortDir.equalsIgnoreCase("DESC") ? 
                   Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<StorageLocationDTO> locations = storageLocationService.getAllStorageLocations(pageable);
        return ResponseEntity.ok(ApiResponse.success("Storage locations retrieved successfully", locations));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<StorageLocationDTO>> getStorageLocationById(@PathVariable Long id) {
        log.info("REST request to get storage location: {}", id);
        
        StorageLocationDTO location = storageLocationService.getStorageLocationById(id);
        return ResponseEntity.ok(ApiResponse.success("Storage location retrieved successfully", location));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK')")
    public ResponseEntity<ApiResponse<StorageLocationDTO>> updateStorageLocation(
            @PathVariable Long id,
            @Valid @RequestBody StorageLocationCreateDTO dto) {
        log.info("REST request to update storage location: {}", id);
        
        StorageLocationDTO updated = storageLocationService.updateStorageLocation(id, dto);
        return ResponseEntity.ok(ApiResponse.success("Storage location updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteStorageLocation(@PathVariable Long id) {
        log.info("REST request to delete storage location: {}", id);
        
        storageLocationService.deleteStorageLocation(id);
        return ResponseEntity.ok(ApiResponse.success("Storage location deleted successfully", null));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK')")
    public ResponseEntity<ApiResponse<StorageLocationDTO>> updateEquipmentStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        log.info("REST request to update equipment status for location {}: {}", id, status);
        
        StorageLocationDTO updated = storageLocationService.updateEquipmentStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Equipment status updated successfully", updated));
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK')")
    public ResponseEntity<ApiResponse<StorageDashboardDTO>> getStorageDashboard() {
        log.info("REST request to get storage dashboard");
        
        StorageDashboardDTO dashboard = storageLocationService.getStorageDashboard();
        return ResponseEntity.ok(ApiResponse.success("Storage dashboard retrieved successfully", dashboard));
    }

    @GetMapping("/type/{locationType}")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<List<StorageLocationDTO>>> getStorageLocationsByType(
            @PathVariable String locationType) {
        log.info("REST request to get storage locations by type: {}", locationType);
        
        List<StorageLocationDTO> locations = storageLocationService.getStorageLocationsByType(locationType);
        return ResponseEntity.ok(ApiResponse.success("Storage locations retrieved successfully", locations));
    }

    @GetMapping("/status/{equipmentStatus}")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK')")
    public ResponseEntity<ApiResponse<List<StorageLocationDTO>>> getStorageLocationsByStatus(
            @PathVariable String equipmentStatus) {
        log.info("REST request to get storage locations by status: {}", equipmentStatus);
        
        List<StorageLocationDTO> locations = storageLocationService.getStorageLocationsByStatus(equipmentStatus);
        return ResponseEntity.ok(ApiResponse.success("Storage locations retrieved successfully", locations));
    }

    @GetMapping("/{id}/capacity")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<Integer>> getAvailableCapacity(@PathVariable Long id) {
        log.info("REST request to get available capacity for location: {}", id);
        
        Integer capacity = storageLocationService.getAvailableCapacity(id);
        return ResponseEntity.ok(ApiResponse.success("Available capacity retrieved successfully", capacity));
    }
}
