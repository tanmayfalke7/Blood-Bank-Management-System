package org.backend.bbms.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.entity.Hospital;
import org.backend.bbms.entity.User;
import org.backend.bbms.exception.BadRequestException;
import org.backend.bbms.exception.ResourceNotFoundException;
import org.backend.bbms.repositories.HospitalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Hospital Service
 * Manages hospital CRUD operations with audit logging
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class HospitalService {

    private final HospitalRepository hospitalRepository;
    private final AuditService auditService;

    /**
     * Create a new hospital record
     * Only HOSPITAL role users can create hospital records
     */
    @Transactional
    public Hospital createHospital(Hospital hospital, User currentUser) {
        log.info("Creating hospital record for user: {}", currentUser.getUsername());
        
        // Validate user role
        if (currentUser == null || currentUser.getRoles() != User.Roles.HOSPITAL) {
            auditService.logSecurityEvent("HOSPITAL_CREATE_DENIED", 
                    currentUser != null ? currentUser.getUsername() : "unknown",
                    "Attempted to create hospital without HOSPITAL role", "WARN");
            throw new BadRequestException("Only HOSPITAL users can create hospital records");
        }
        
        // Check if hospital already exists for this user
        if (hospitalRepository.existsByUser(currentUser)) {
            throw new BadRequestException("Hospital record already exists for this user");
        }
        
        // Link hospital to user
        hospital.setUser(currentUser);
        
        Hospital saved = hospitalRepository.save(hospital);
        
        auditService.logDataModification(currentUser.getUsername(), "Hospital", 
                saved.getHospitalId().toString(), "CREATE", 
                "Hospital created: " + saved.getHospitalName());
        
        log.info("Hospital created successfully: {} (ID: {})", saved.getHospitalName(), saved.getHospitalId());
        
        return saved;
    }

    /**
     * Get all hospitals
     */
    @Transactional(readOnly = true)
    public List<Hospital> getAllHospitals() {
        log.info("Fetching all hospitals");
        return hospitalRepository.findAll();
    }

    /**
     * Get hospital by ID
     */
    @Transactional(readOnly = true)
    public Hospital getHospitalById(Long id) {
        log.info("Fetching hospital by ID: {}", id);
        return hospitalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital not found with ID: " + id));
    }

    /**
     * Get hospital by user
     */
    @Transactional(readOnly = true)
    public Hospital getHospitalByUser(User user) {
        log.info("Fetching hospital for user: {}", user.getUsername());
        return hospitalRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital not found for user: " + user.getUsername()));
    }

    /**
     * Update hospital information
     */
    @Transactional
    public Hospital updateHospital(Long id, Hospital updatedHospital) {
        log.info("Updating hospital with ID: {}", id);
        
        Hospital hospital = getHospitalById(id);
        
        // Update fields
        if (updatedHospital.getHospitalName() != null) {
            hospital.setHospitalName(updatedHospital.getHospitalName());
        }
        if (updatedHospital.getContactPerson() != null) {
            hospital.setContactPerson(updatedHospital.getContactPerson());
        }
        if (updatedHospital.getPhone() != null) {
            hospital.setPhone(updatedHospital.getPhone());
        }
        if (updatedHospital.getAddress() != null) {
            hospital.setAddress(updatedHospital.getAddress());
        }
        
        Hospital saved = hospitalRepository.save(hospital);
        
        auditService.logDataModification(
                hospital.getUser() != null ? hospital.getUser().getUsername() : "system",
                "Hospital", id.toString(), "UPDATE", 
                "Hospital updated: " + saved.getHospitalName());
        
        log.info("Hospital updated successfully: {}", saved.getHospitalName());
        
        return saved;
    }

    /**
     * Delete hospital
     */
    @Transactional
    public void deleteHospital(Long id) {
        log.info("Deleting hospital with ID: {}", id);
        
        Hospital hospital = getHospitalById(id);
        
        hospitalRepository.deleteById(id);
        
        auditService.logDataModification(
                hospital.getUser() != null ? hospital.getUser().getUsername() : "system",
                "Hospital", id.toString(), "DELETE", 
                "Hospital deleted: " + hospital.getHospitalName());
        
        log.info("Hospital deleted successfully: {}", hospital.getHospitalName());
    }
}
