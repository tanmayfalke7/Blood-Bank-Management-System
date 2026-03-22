package org.backend.bbms.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.ApiResponse;
import org.backend.bbms.entity.Hospital;
import org.backend.bbms.entity.User;
import org.backend.bbms.services.HospitalService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Hospital Controller
 * Manages hospital CRUD operations
 */
@RestController
@RequestMapping("/api/hospitals")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
public class HospitalController {

    private final HospitalService hospitalService;

    /**
     * Create a new hospital
     * Only HOSPITAL role users can create
     */
    @PostMapping("/createHospital")
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<?> createHospital(
            @Valid @RequestBody Hospital hospital,
            HttpServletRequest request
    ) {
        log.info("Creating hospital via API");
        
        User currentUser = (User) request.getAttribute("user");
        Hospital savedHospital = hospitalService.createHospital(hospital, currentUser);
        
        return ResponseEntity.status(201)
                .body(ApiResponse.success("Hospital created successfully", savedHospital));
    }

    /**
     * Get all hospitals
     * Accessible by ADMIN and BLOOD_BANK roles
     */
    @GetMapping("/getAllHospitals")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK')")
    public ResponseEntity<?> getAllHospitals() {
        log.info("Fetching all hospitals");
        
        List<Hospital> hospitals = hospitalService.getAllHospitals();
        
        return ResponseEntity.ok(ApiResponse.success(
                "Hospitals retrieved successfully", hospitals));
    }

    /**
     * Get hospital by ID
     */
    @GetMapping("/getById/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'HOSPITAL')")
    public ResponseEntity<?> getHospitalById(@PathVariable Long id) {
        log.info("Fetching hospital by ID: {}", id);
        
        Hospital hospital = hospitalService.getHospitalById(id);
        
        return ResponseEntity.ok(ApiResponse.success(
                "Hospital retrieved successfully", hospital));
    }

    /**
     * Update hospital information
     * Only the hospital owner or ADMIN can update
     */
    @PutMapping("/updateHospital/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HOSPITAL')")
    public ResponseEntity<?> updateHospital(
            @PathVariable Long id,
            @Valid @RequestBody Hospital hospital
    ) {
        log.info("Updating hospital ID: {}", id);
        
        Hospital updated = hospitalService.updateHospital(id, hospital);
        
        return ResponseEntity.ok(ApiResponse.success(
                "Hospital updated successfully", updated));
    }

    /**
     * Delete hospital
     * Only ADMIN can delete
     */
    @DeleteMapping("/deleteHospitalData/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteHospitalData(@PathVariable Long id) {
        log.info("Deleting hospital ID: {}", id);
        
        hospitalService.deleteHospital(id);
        
        return ResponseEntity.ok(ApiResponse.success(
                "Hospital deleted successfully", null));
    }

    /**
     * Get current user's hospital
     * For HOSPITAL role users to get their own hospital info
     */
    @GetMapping("/my-hospital")
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<?> getMyHospital(HttpServletRequest request) {
        log.info("Fetching current user's hospital");
        
        User currentUser = (User) request.getAttribute("user");
        Hospital hospital = hospitalService.getHospitalByUser(currentUser);
        
        return ResponseEntity.ok(ApiResponse.success(
                "Hospital retrieved successfully", hospital));
    }
}
