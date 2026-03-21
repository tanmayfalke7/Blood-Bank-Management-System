package org.backend.bbms.controllers.bloodbank;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.ApiResponse;
import org.backend.bbms.DTO.bloodbank.ComponentTypeCreateDTO;
import org.backend.bbms.DTO.bloodbank.ComponentTypeDTO;
import org.backend.bbms.services.bloodbank.ComponentTypeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bloodbank/component-types")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ComponentTypeController {

    private final ComponentTypeService componentTypeService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'BLOOD_BANK')")
    public ResponseEntity<ApiResponse<ComponentTypeDTO>> createComponentType(
            @Valid @RequestBody ComponentTypeCreateDTO dto) {
        log.info("REST request to create component type: {}", dto.getName());
        ComponentTypeDTO created = componentTypeService.createComponentType(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Component type created successfully", created));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<ComponentTypeDTO>> getComponentTypeById(@PathVariable Long id) {
        log.info("REST request to get component type by ID: {}", id);
        ComponentTypeDTO componentType = componentTypeService.getComponentTypeById(id);
        return ResponseEntity.ok(ApiResponse.success("Component type retrieved successfully", componentType));
    }

    @GetMapping("/name/{name}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<ComponentTypeDTO>> getComponentTypeByName(@PathVariable String name) {
        log.info("REST request to get component type by name: {}", name);
        ComponentTypeDTO componentType = componentTypeService.getComponentTypeByName(name);
        return ResponseEntity.ok(ApiResponse.success("Component type retrieved successfully", componentType));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<List<ComponentTypeDTO>>> getAllComponentTypes() {
        log.info("REST request to get all component types");
        List<ComponentTypeDTO> componentTypes = componentTypeService.getAllComponentTypes();
        return ResponseEntity.ok(ApiResponse.success("Component types retrieved successfully", componentTypes));
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<List<ComponentTypeDTO>>> getActiveComponentTypes() {
        log.info("REST request to get active component types");
        List<ComponentTypeDTO> componentTypes = componentTypeService.getActiveComponentTypes();
        return ResponseEntity.ok(ApiResponse.success("Active component types retrieved successfully", componentTypes));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'BLOOD_BANK')")
    public ResponseEntity<ApiResponse<ComponentTypeDTO>> updateComponentType(
            @PathVariable Long id,
            @Valid @RequestBody ComponentTypeCreateDTO dto) {
        log.info("REST request to update component type ID: {}", id);
        ComponentTypeDTO updated = componentTypeService.updateComponentType(id, dto);
        return ResponseEntity.ok(ApiResponse.success("Component type updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'BLOOD_BANK')")
    public ResponseEntity<ApiResponse<Void>> deleteComponentType(@PathVariable Long id) {
        log.info("REST request to delete component type ID: {}", id);
        componentTypeService.deleteComponentType(id);
        return ResponseEntity.ok(ApiResponse.success("Component type deleted successfully", null));
    }
}
