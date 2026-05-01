package org.backend.bbms.controllers.bloodbank;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.ApiResponse;
import org.backend.bbms.DTO.bloodbank.BloodComponentDTO;
import org.backend.bbms.DTO.bloodbank.ComponentInventoryDTO;
import org.backend.bbms.DTO.bloodbank.ComponentSeparationDTO;
import org.backend.bbms.entity.BloodComponent;
import org.backend.bbms.entity.Donor;
import org.backend.bbms.entity.User;
import org.backend.bbms.services.bloodbank.BloodComponentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bloodbank/components")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class BloodComponentController {

    private final BloodComponentService componentService;

    @PostMapping("/separate")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<List<BloodComponentDTO>>> separateBloodIntoComponents(
            @Valid @RequestBody ComponentSeparationDTO dto,
            HttpServletRequest request) {
        log.info("REST request to separate blood unit {} into components", dto.getBloodUnitId());
        User currentUser = (User) request.getAttribute("user");
        List<BloodComponentDTO> components = componentService.separateBloodIntoComponents(dto, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Blood unit separated into " + components.size() + " components successfully", components));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<BloodComponentDTO>> getComponentById(@PathVariable Long id) {
        log.info("REST request to get component by ID: {}", id);
        BloodComponentDTO component = componentService.getComponentById(id);
        return ResponseEntity.ok(ApiResponse.success("Component retrieved successfully", component));
    }

    @GetMapping("/code/{code}")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<BloodComponentDTO>> getComponentByCode(@PathVariable String code) {
        log.info("REST request to get component by code: {}", code);
        BloodComponentDTO component = componentService.getComponentByCode(code);
        return ResponseEntity.ok(ApiResponse.success("Component retrieved successfully", component));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<Page<BloodComponentDTO>>> getAllComponents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "componentId") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        log.info("REST request to get all components - page: {}, size: {}", page, size);
        
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<BloodComponentDTO> components = componentService.getAllComponents(pageable);
        return ResponseEntity.ok(ApiResponse.success("Components retrieved successfully", components));
    }

    @GetMapping("/blood-unit/{bloodUnitId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<List<BloodComponentDTO>>> getComponentsByBloodUnit(
            @PathVariable Long bloodUnitId) {
        log.info("REST request to get components by blood unit ID: {}", bloodUnitId);
        List<BloodComponentDTO> components = componentService.getComponentsByBloodUnit(bloodUnitId);
        return ResponseEntity.ok(ApiResponse.success("Components retrieved successfully", components));
    }

    @GetMapping("/type/{componentTypeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<List<BloodComponentDTO>>> getComponentsByType(
            @PathVariable Long componentTypeId) {
        log.info("REST request to get components by type ID: {}", componentTypeId);
        List<BloodComponentDTO> components = componentService.getComponentsByType(componentTypeId);
        return ResponseEntity.ok(ApiResponse.success("Components retrieved successfully", components));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<List<BloodComponentDTO>>> getComponentsByStatus(
            @PathVariable BloodComponent.ComponentStatus status) {
        log.info("REST request to get components by status: {}", status);
        List<BloodComponentDTO> components = componentService.getComponentsByStatus(status);
        return ResponseEntity.ok(ApiResponse.success("Components retrieved successfully", components));
    }

    @GetMapping("/blood-group/{bloodGroup}")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<List<BloodComponentDTO>>> getComponentsByBloodGroup(
            @PathVariable Donor.BloodGroup bloodGroup) {
        log.info("REST request to get components by blood group: {}", bloodGroup);
        List<BloodComponentDTO> components = componentService.getComponentsByBloodGroup(bloodGroup);
        return ResponseEntity.ok(ApiResponse.success("Components retrieved successfully", components));
    }

    @GetMapping("/filter")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<List<BloodComponentDTO>>> getComponentsByBloodGroupAndStatus(
            @RequestParam Donor.BloodGroup bloodGroup,
            @RequestParam BloodComponent.ComponentStatus status) {
        log.info("REST request to get components by blood group: {} and status: {}", bloodGroup, status);
        List<BloodComponentDTO> components = componentService.getComponentsByBloodGroupAndStatus(bloodGroup, status);
        return ResponseEntity.ok(ApiResponse.success("Components retrieved successfully", components));
    }

    @GetMapping("/expiring")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<List<BloodComponentDTO>>> getExpiringComponents(
            @RequestParam(defaultValue = "7") int days) {
        log.info("REST request to get components expiring in {} days", days);
        List<BloodComponentDTO> components = componentService.getExpiringComponents(days);
        return ResponseEntity.ok(ApiResponse.success("Expiring components retrieved successfully", components));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<BloodComponentDTO>> updateComponentStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        log.info("REST request to update component status for ID: {}", id);
        User currentUser = (User) httpRequest.getAttribute("user");
        
        BloodComponent.ComponentStatus status = BloodComponent.ComponentStatus.valueOf(
                request.get("status").toString());
        String notes = request.containsKey("notes") ? request.get("notes").toString() : null;
        
        BloodComponentDTO updated = componentService.updateComponentStatus(id, status, notes, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Component status updated successfully", updated));
    }

    @GetMapping("/inventory")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<List<ComponentInventoryDTO>>> getComponentInventory() {
        log.info("REST request to get component inventory");
        List<ComponentInventoryDTO> inventory = componentService.getComponentInventory();
        return ResponseEntity.ok(ApiResponse.success("Component inventory retrieved successfully", inventory));
    }

    @GetMapping("/statistics/count-by-status")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<Long>> countByStatus(@RequestParam BloodComponent.ComponentStatus status) {
        log.info("REST request to count components by status: {}", status);
        long count = componentService.countByStatus(status);
        return ResponseEntity.ok(ApiResponse.success("Count retrieved successfully", count));
    }

    @GetMapping("/statistics/available-by-blood-group")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<Long>> countAvailableByBloodGroup(@RequestParam Donor.BloodGroup bloodGroup) {
        log.info("REST request to count available components by blood group: {}", bloodGroup);
        long count = componentService.countAvailableByBloodGroup(bloodGroup);
        return ResponseEntity.ok(ApiResponse.success("Count retrieved successfully", count));
    }

    @GetMapping("/statistics/available-by-type")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<Long>> countAvailableByComponentType(@RequestParam Long componentTypeId) {
        log.info("REST request to count available components by type ID: {}", componentTypeId);
        long count = componentService.countAvailableByComponentType(componentTypeId);
        return ResponseEntity.ok(ApiResponse.success("Count retrieved successfully", count));
    }
}
