package org.backend.bbms.services.bloodbank;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.Utils.BloodGroupUtil;
import org.backend.bbms.DTO.bloodbank.*;
import org.backend.bbms.entity.*;
import org.backend.bbms.exception.BadRequestException;
import org.backend.bbms.exception.ResourceNotFoundException;
import org.backend.bbms.repositories.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BloodUnitService {

    private final BloodUnitRepository bloodUnitRepository;
    private final BloodUnitHistoryRepository historyRepository;
    private final DonorRepository donorRepository;
    private final UserRepository userRepository;
    private final BloodInventorySyncService inventorySyncService;

    @Transactional
    public BloodUnitDTO registerBloodUnit(BloodUnitCreateDTO dto, User currentUser) {
        log.info("Registering new blood unit with barcode: {}", dto.getBarcode());

        // Validate barcode uniqueness
        if (bloodUnitRepository.existsByBarcode(dto.getBarcode())) {
            throw new BadRequestException("Blood unit with barcode " + dto.getBarcode() + " already exists");
        }

        // Validate donor exists
        Donor donor = donorRepository.findById(dto.getDonorId())
                .orElseThrow(() -> new ResourceNotFoundException("Donor not found with id: " + dto.getDonorId()));

        // Validate blood group matches donor's blood group
        if (donor.getBloodGroup() == null) {
            throw new BadRequestException("Selected donor does not have a blood group on record");
        }
        if (!donor.getBloodGroup().equals(dto.getBloodGroup())) {
            throw new BadRequestException(
                    "Blood group mismatch. Donor's blood group is " + BloodGroupUtil.toDisplay(donor.getBloodGroup())
            );
        }

        // Validate collection date is not in future
        if (dto.getCollectionDate().isAfter(LocalDate.now())) {
            throw new BadRequestException("Collection date cannot be in the future");
        }

        // Validate expiry date is after collection date
        if (dto.getExpiryDate().isBefore(dto.getCollectionDate())) {
            throw new BadRequestException("Expiry date must be after collection date");
        }

        // Create blood unit
        BloodUnit.RhFactor rhFactor = dto.getRhFactor() != null
                ? dto.getRhFactor()
                : deriveRhFactor(dto.getBloodGroup());

        BloodUnit bloodUnit = BloodUnit.builder()
                .barcode(dto.getBarcode())
                .donor(donor)
                .bloodGroup(dto.getBloodGroup())
                .rhFactor(rhFactor)
                .volumeMl(dto.getVolumeMl())
                .collectionDate(dto.getCollectionDate())
                .collectionTime(dto.getCollectionTime())
                .expiryDate(dto.getExpiryDate())
                .status(BloodUnit.BloodUnitStatus.COLLECTED)
                .notes(dto.getNotes())
                .isWholeBlood(dto.getIsWholeBlood() != null ? dto.getIsWholeBlood() : true)
                .createdBy(currentUser)
                .build();

        BloodUnit savedUnit = bloodUnitRepository.save(bloodUnit);
        inventorySyncService.syncStatusChange(savedUnit, null, savedUnit.getStatus());

        // Create history entry
        createHistoryEntry(savedUnit, null, BloodUnit.BloodUnitStatus.COLLECTED, currentUser, "Blood unit registered");

        // Update donor's last donation date
        donor.setLastDonationDate(dto.getCollectionDate());
        donor.setEligible(false);
        donorRepository.save(donor);

        log.info("Blood unit registered successfully with ID: {}", savedUnit.getBloodUnitId());
        return convertToDTO(savedUnit);
    }

    @Transactional(readOnly = true)
    public BloodUnitDTO getBloodUnitById(Long id) {
        log.info("Fetching blood unit with ID: {}", id);
        BloodUnit bloodUnit = bloodUnitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Blood unit not found with id: " + id));
        return convertToDTO(bloodUnit);
    }

    @Transactional(readOnly = true)
    public BloodUnitDTO getBloodUnitByBarcode(String barcode) {
        log.info("Fetching blood unit with barcode: {}", barcode);
        BloodUnit bloodUnit = bloodUnitRepository.findByBarcode(barcode)
                .orElseThrow(() -> new ResourceNotFoundException("Blood unit not found with barcode: " + barcode));
        return convertToDTO(bloodUnit);
    }

    @Transactional(readOnly = true)
    public Page<BloodUnitDTO> getAllBloodUnits(Pageable pageable) {
        log.info("Fetching all blood units with pagination");
        Page<BloodUnit> bloodUnits = bloodUnitRepository.findAll(pageable);
        List<BloodUnitDTO> dtos = bloodUnits.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new PageImpl<>(dtos, pageable, bloodUnits.getTotalElements());
    }

    @Transactional(readOnly = true)
    public List<BloodUnitDTO> getBloodUnitsByBloodGroup(Donor.BloodGroup bloodGroup) {
        log.info("Fetching blood units by blood group: {}", bloodGroup);
        return bloodUnitRepository.findByBloodGroup(bloodGroup).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BloodUnitDTO> getBloodUnitsByStatus(BloodUnit.BloodUnitStatus status) {
        log.info("Fetching blood units by status: {}", status);
        return bloodUnitRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BloodUnitDTO> getBloodUnitsByBloodGroupAndStatus(Donor.BloodGroup bloodGroup, BloodUnit.BloodUnitStatus status) {
        log.info("Fetching blood units by blood group: {} and status: {}", bloodGroup, status);
        return bloodUnitRepository.findByBloodGroupAndStatus(bloodGroup, status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BloodUnitDTO> getBloodUnitsByDonor(Long donorId) {
        log.info("Fetching blood units by donor ID: {}", donorId);
        return bloodUnitRepository.findByDonorDonorId(donorId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BloodUnitDTO> getExpiringUnits(int days) {
        log.info("Fetching blood units expiring in {} days", days);
        LocalDate targetDate = LocalDate.now().plusDays(days);
        return bloodUnitRepository.findExpiringUnits(targetDate).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BloodUnitDTO> getBloodUnitsByCollectionDateRange(LocalDate startDate, LocalDate endDate) {
        log.info("Fetching blood units collected between {} and {}", startDate, endDate);
        return bloodUnitRepository.findByCollectionDateRange(startDate, endDate).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public BloodUnitDTO updateBloodUnit(Long id, BloodUnitUpdateDTO dto, User currentUser) {
        log.info("Updating blood unit with ID: {}", id);

        BloodUnit bloodUnit = bloodUnitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Blood unit not found with id: " + id));

        // Validate blood unit is not issued or discarded
        if (bloodUnit.getStatus() == BloodUnit.BloodUnitStatus.ISSUED ||
            bloodUnit.getStatus() == BloodUnit.BloodUnitStatus.DISCARDED) {
            throw new BadRequestException("Cannot update blood unit with status: " + bloodUnit.getStatus());
        }

        boolean changed = false;

        if (dto.getVolumeMl() != null && !dto.getVolumeMl().equals(bloodUnit.getVolumeMl())) {
            bloodUnit.setVolumeMl(dto.getVolumeMl());
            changed = true;
        }

        if (dto.getExpiryDate() != null && !dto.getExpiryDate().equals(bloodUnit.getExpiryDate())) {
            if (dto.getExpiryDate().isBefore(bloodUnit.getCollectionDate())) {
                throw new BadRequestException("Expiry date must be after collection date");
            }
            bloodUnit.setExpiryDate(dto.getExpiryDate());
            changed = true;
        }

        if (dto.getNotes() != null) {
            bloodUnit.setNotes(dto.getNotes());
            changed = true;
        }

        if (changed) {
            BloodUnit updatedUnit = bloodUnitRepository.save(bloodUnit);
            log.info("Blood unit updated successfully");
            return convertToDTO(updatedUnit);
        }

        return convertToDTO(bloodUnit);
    }

    @Transactional
    public BloodUnitDTO updateBloodUnitStatus(Long id, BloodUnitStatusUpdateDTO dto, User currentUser) {
        log.info("Updating status for blood unit ID: {} to {}", id, dto.getStatus());

        BloodUnit bloodUnit = bloodUnitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Blood unit not found with id: " + id));

        BloodUnit.BloodUnitStatus oldStatus = bloodUnit.getStatus();
        BloodUnit.BloodUnitStatus newStatus = dto.getStatus();

        // Validate status transition
        validateStatusTransition(oldStatus, newStatus);

        // Update status
        bloodUnit.setStatus(newStatus);
        if (dto.getNotes() != null) {
            bloodUnit.setNotes(dto.getNotes());
        }

        BloodUnit updatedUnit = bloodUnitRepository.save(bloodUnit);
        inventorySyncService.syncStatusChange(updatedUnit, oldStatus, newStatus);

        if (newStatus == BloodUnit.BloodUnitStatus.TESTED_NEGATIVE) {
            bloodUnit.getDonor().setEligible(true);
            donorRepository.save(bloodUnit.getDonor());
        } else if (newStatus == BloodUnit.BloodUnitStatus.TESTED_POSITIVE ||
                newStatus == BloodUnit.BloodUnitStatus.DISCARDED) {
            bloodUnit.getDonor().setEligible(false);
            donorRepository.save(bloodUnit.getDonor());
        }

        // Create history entry
        createHistoryEntry(updatedUnit, oldStatus, newStatus, currentUser, dto.getNotes());

        log.info("Blood unit status updated from {} to {}", oldStatus, newStatus);
        return convertToDTO(updatedUnit);
    }

    @Transactional
    public void deleteBloodUnit(Long id, User currentUser) {
        log.info("Deleting blood unit with ID: {}", id);

        BloodUnit bloodUnit = bloodUnitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Blood unit not found with id: " + id));

        // Only allow deletion if not issued
        if (bloodUnit.getStatus() == BloodUnit.BloodUnitStatus.ISSUED) {
            throw new BadRequestException("Cannot delete issued blood unit");
        }

        // Soft delete by marking as discarded
        BloodUnit.BloodUnitStatus oldStatus = bloodUnit.getStatus();
        bloodUnit.setStatus(BloodUnit.BloodUnitStatus.DISCARDED);
        BloodUnit updatedUnit = bloodUnitRepository.save(bloodUnit);
        inventorySyncService.syncStatusChange(updatedUnit, oldStatus, BloodUnit.BloodUnitStatus.DISCARDED);

        // Create history entry
        createHistoryEntry(updatedUnit, oldStatus, BloodUnit.BloodUnitStatus.DISCARDED, 
                          currentUser, "Blood unit deleted");

        log.info("Blood unit marked as discarded");
    }

    @Transactional(readOnly = true)
    public List<BloodUnitHistoryDTO> getBloodUnitHistory(Long bloodUnitId) {
        log.info("Fetching history for blood unit ID: {}", bloodUnitId);

        // Verify blood unit exists
        if (!bloodUnitRepository.existsById(bloodUnitId)) {
            throw new ResourceNotFoundException("Blood unit not found with id: " + bloodUnitId);
        }

        return historyRepository.findByBloodUnitBloodUnitIdOrderByChangedAtDesc(bloodUnitId).stream()
                .map(this::convertHistoryToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public long countByStatus(BloodUnit.BloodUnitStatus status) {
        return bloodUnitRepository.countByStatus(status);
    }

    @Transactional(readOnly = true)
    public long countAvailableByBloodGroup(Donor.BloodGroup bloodGroup) {
        return bloodUnitRepository.countAvailableByBloodGroup(bloodGroup);
    }

    // Helper methods

    private void validateStatusTransition(BloodUnit.BloodUnitStatus from, BloodUnit.BloodUnitStatus to) {
        // Define valid transitions
        if (from == to) {
            throw new BadRequestException("Blood unit is already in " + to + " status");
        }

        // Cannot change from terminal states
        if (from == BloodUnit.BloodUnitStatus.ISSUED || from == BloodUnit.BloodUnitStatus.DISCARDED) {
            throw new BadRequestException("Cannot change status from " + from);
        }

        // Cannot go back to COLLECTED
        if (to == BloodUnit.BloodUnitStatus.COLLECTED && from != BloodUnit.BloodUnitStatus.COLLECTED) {
            throw new BadRequestException("Cannot revert to COLLECTED status");
        }

        // TESTED_POSITIVE should lead to DISCARDED
        if (from == BloodUnit.BloodUnitStatus.TESTED_POSITIVE && to != BloodUnit.BloodUnitStatus.DISCARDED) {
            throw new BadRequestException("Blood unit that tested positive must be discarded");
        }
    }

    private void createHistoryEntry(BloodUnit bloodUnit, BloodUnit.BloodUnitStatus statusFrom,
                                   BloodUnit.BloodUnitStatus statusTo, User user, String notes) {
        BloodUnitHistory history = BloodUnitHistory.builder()
                .bloodUnit(bloodUnit)
                .statusFrom(statusFrom)
                .statusTo(statusTo)
                .changedBy(user)
                .notes(notes)
                .build();
        historyRepository.save(history);
    }

    private BloodUnitDTO convertToDTO(BloodUnit bloodUnit) {
        int daysUntilExpiry = (int) ChronoUnit.DAYS.between(LocalDate.now(), bloodUnit.getExpiryDate());

        return BloodUnitDTO.builder()
                .bloodUnitId(bloodUnit.getBloodUnitId())
                .barcode(bloodUnit.getBarcode())
                .donorId(bloodUnit.getDonor().getDonorId())
                .donorName(bloodUnit.getDonor().getName())
                .bloodGroup(bloodUnit.getBloodGroup())
                .bloodGroupLabel(BloodGroupUtil.toDisplay(bloodUnit.getBloodGroup()))
                .rhFactor(bloodUnit.getRhFactor())
                .volumeMl(bloodUnit.getVolumeMl())
                .collectionDate(bloodUnit.getCollectionDate())
                .collectionTime(bloodUnit.getCollectionTime())
                .expiryDate(bloodUnit.getExpiryDate())
                .status(bloodUnit.getStatus())
                .notes(bloodUnit.getNotes())
                .isWholeBlood(bloodUnit.getIsWholeBlood())
                .createdAt(bloodUnit.getCreatedAt())
                .updatedAt(bloodUnit.getUpdatedAt())
                .createdByUsername(bloodUnit.getCreatedBy().getUsername())
                .daysUntilExpiry(daysUntilExpiry)
                .build();
    }

    private BloodUnitHistoryDTO convertHistoryToDTO(BloodUnitHistory history) {
        return BloodUnitHistoryDTO.builder()
                .historyId(history.getHistoryId())
                .bloodUnitId(history.getBloodUnit().getBloodUnitId())
                .barcode(history.getBloodUnit().getBarcode())
                .statusFrom(history.getStatusFrom())
                .statusTo(history.getStatusTo())
                .changedAt(history.getChangedAt())
                .changedByUsername(history.getChangedBy().getUsername())
                .notes(history.getNotes())
                .build();
    }

    private BloodUnit.RhFactor deriveRhFactor(Donor.BloodGroup bloodGroup) {
        return bloodGroup.name().endsWith("NEGATIVE")
                ? BloodUnit.RhFactor.NEGATIVE
                : BloodUnit.RhFactor.POSITIVE;
    }
}
