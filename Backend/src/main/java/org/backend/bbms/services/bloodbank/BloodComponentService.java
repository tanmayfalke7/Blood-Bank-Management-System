package org.backend.bbms.services.bloodbank;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.bloodbank.BloodComponentDTO;
import org.backend.bbms.DTO.bloodbank.ComponentInventoryDTO;
import org.backend.bbms.DTO.bloodbank.ComponentSeparationDTO;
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
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BloodComponentService {

    private final BloodComponentRepository componentRepository;
    private final ComponentTypeRepository componentTypeRepository;
    private final BloodUnitRepository bloodUnitRepository;
    private final BloodUnitHistoryRepository historyRepository;
    private final BloodInventorySyncService inventorySyncService;

    @Transactional
    public List<BloodComponentDTO> separateBloodIntoComponents(ComponentSeparationDTO dto, User currentUser) {
        log.info("Separating blood unit {} into components", dto.getBloodUnitId());

        // Validate blood unit exists
        BloodUnit bloodUnit = bloodUnitRepository.findById(dto.getBloodUnitId())
                .orElseThrow(() -> new ResourceNotFoundException("Blood unit not found with id: " + dto.getBloodUnitId()));

        // Validate blood unit status
        if (bloodUnit.getStatus() != BloodUnit.BloodUnitStatus.TESTED_NEGATIVE &&
            bloodUnit.getStatus() != BloodUnit.BloodUnitStatus.AVAILABLE) {
            throw new BadRequestException("Blood unit must be TESTED_NEGATIVE or AVAILABLE to separate into components. Current status: " + bloodUnit.getStatus());
        }

        // Validate separation date
        if (dto.getSeparationDate().isBefore(bloodUnit.getCollectionDate())) {
            throw new BadRequestException("Separation date cannot be before collection date");
        }

        if (dto.getSeparationDate().isAfter(LocalDate.now())) {
            throw new BadRequestException("Separation date cannot be in the future");
        }

        // Validate component codes are unique
        for (ComponentSeparationDTO.ComponentItem item : dto.getComponents()) {
            if (componentRepository.existsByComponentCode(item.getComponentCode())) {
                throw new BadRequestException("Component code '" + item.getComponentCode() + "' already exists");
            }
        }

        // Validate total volume doesn't exceed blood unit volume
        int totalVolume = dto.getComponents().stream()
                .mapToInt(ComponentSeparationDTO.ComponentItem::getVolumeMl)
                .sum();
        if (totalVolume > bloodUnit.getVolumeMl()) {
            throw new BadRequestException("Total component volume (" + totalVolume + " ml) exceeds blood unit volume (" + bloodUnit.getVolumeMl() + " ml)");
        }

        List<BloodComponent> components = new ArrayList<>();

        // Create components
        for (ComponentSeparationDTO.ComponentItem item : dto.getComponents()) {
            ComponentType componentType = componentTypeRepository.findById(item.getComponentTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Component type not found with id: " + item.getComponentTypeId()));

            if (!componentType.getIsActive()) {
                throw new BadRequestException("Component type '" + componentType.getName() + "' is not active");
            }

            // Calculate expiry date based on component type
            LocalDate expiryDate = dto.getSeparationDate().plusDays(componentType.getDefaultExpiryDays());

            BloodComponent component = BloodComponent.builder()
                    .bloodUnit(bloodUnit)
                    .componentType(componentType)
                    .componentCode(item.getComponentCode())
                    .bloodGroup(bloodUnit.getBloodGroup())
                    .rhFactor(bloodUnit.getRhFactor())
                    .volumeMl(item.getVolumeMl())
                    .separationDate(dto.getSeparationDate())
                    .separationTime(dto.getSeparationTime())
                    .expiryDate(expiryDate)
                    .status(BloodComponent.ComponentStatus.AVAILABLE)
                    .notes(item.getNotes())
                    .createdBy(currentUser)
                    .build();

            components.add(componentRepository.save(component));
        }

        // Update blood unit status to PROCESSING
        BloodUnit.BloodUnitStatus oldStatus = bloodUnit.getStatus();
        bloodUnit.setStatus(BloodUnit.BloodUnitStatus.PROCESSING);
        bloodUnit.setIsWholeBlood(false);
        if (dto.getNotes() != null) {
            bloodUnit.setNotes(dto.getNotes());
        }
        BloodUnit updatedUnit = bloodUnitRepository.save(bloodUnit);
        inventorySyncService.syncStatusChange(updatedUnit, oldStatus, BloodUnit.BloodUnitStatus.PROCESSING);

        // Create history entry
        BloodUnitHistory history = BloodUnitHistory.builder()
                .bloodUnit(updatedUnit)
                .statusFrom(oldStatus)
                .statusTo(BloodUnit.BloodUnitStatus.PROCESSING)
                .changedBy(currentUser)
                .notes("Blood unit separated into " + components.size() + " components")
                .build();
        historyRepository.save(history);

        log.info("Successfully separated blood unit into {} components", components.size());
        return components.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BloodComponentDTO getComponentById(Long id) {
        log.info("Fetching blood component with ID: {}", id);
        BloodComponent component = componentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Blood component not found with id: " + id));
        return convertToDTO(component);
    }

    @Transactional(readOnly = true)
    public BloodComponentDTO getComponentByCode(String code) {
        log.info("Fetching blood component with code: {}", code);
        BloodComponent component = componentRepository.findByComponentCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Blood component not found with code: " + code));
        return convertToDTO(component);
    }

    @Transactional(readOnly = true)
    public Page<BloodComponentDTO> getAllComponents(Pageable pageable) {
        log.info("Fetching all blood components with pagination");
        Page<BloodComponent> components = componentRepository.findAll(pageable);
        List<BloodComponentDTO> dtos = components.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new PageImpl<>(dtos, pageable, components.getTotalElements());
    }

    @Transactional(readOnly = true)
    public List<BloodComponentDTO> getComponentsByBloodUnit(Long bloodUnitId) {
        log.info("Fetching components for blood unit ID: {}", bloodUnitId);
        return componentRepository.findByBloodUnitBloodUnitId(bloodUnitId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BloodComponentDTO> getComponentsByType(Long componentTypeId) {
        log.info("Fetching components by type ID: {}", componentTypeId);
        return componentRepository.findByComponentTypeComponentTypeId(componentTypeId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BloodComponentDTO> getComponentsByStatus(BloodComponent.ComponentStatus status) {
        log.info("Fetching components by status: {}", status);
        return componentRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BloodComponentDTO> getComponentsByBloodGroup(Donor.BloodGroup bloodGroup) {
        log.info("Fetching components by blood group: {}", bloodGroup);
        return componentRepository.findByBloodGroup(bloodGroup).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BloodComponentDTO> getComponentsByBloodGroupAndStatus(Donor.BloodGroup bloodGroup, 
                                                                       BloodComponent.ComponentStatus status) {
        log.info("Fetching components by blood group: {} and status: {}", bloodGroup, status);
        return componentRepository.findByBloodGroupAndStatus(bloodGroup, status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BloodComponentDTO> getExpiringComponents(int days) {
        log.info("Fetching components expiring in {} days", days);
        LocalDate targetDate = LocalDate.now().plusDays(days);
        return componentRepository.findExpiringComponents(targetDate).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public BloodComponentDTO updateComponentStatus(Long id, BloodComponent.ComponentStatus newStatus, 
                                                   String notes, User currentUser) {
        log.info("Updating status for component ID: {} to {}", id, newStatus);

        BloodComponent component = componentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Blood component not found with id: " + id));

        BloodComponent.ComponentStatus oldStatus = component.getStatus();

        // Validate status transition
        validateComponentStatusTransition(oldStatus, newStatus);

        component.setStatus(newStatus);
        if (notes != null) {
            component.setNotes(notes);
        }

        BloodComponent updated = componentRepository.save(component);
        log.info("Component status updated from {} to {}", oldStatus, newStatus);
        return convertToDTO(updated);
    }

    @Transactional(readOnly = true)
    public List<ComponentInventoryDTO> getComponentInventory() {
        log.info("Fetching component inventory summary");
        
        List<ComponentInventoryDTO> inventory = new ArrayList<>();
        List<ComponentType> activeTypes = componentTypeRepository.findAllActive();
        
        for (ComponentType type : activeTypes) {
            for (Donor.BloodGroup bloodGroup : Donor.BloodGroup.values()) {
                long available = componentRepository.findByComponentTypeAndStatus(
                        type.getComponentTypeId(), BloodComponent.ComponentStatus.AVAILABLE).stream()
                        .filter(c -> c.getBloodGroup() == bloodGroup)
                        .count();
                
                long reserved = componentRepository.findByComponentTypeAndStatus(
                        type.getComponentTypeId(), BloodComponent.ComponentStatus.RESERVED).stream()
                        .filter(c -> c.getBloodGroup() == bloodGroup)
                        .count();
                
                long total = available + reserved;
                
                if (total > 0) {
                    inventory.add(ComponentInventoryDTO.builder()
                            .componentTypeName(type.getName())
                            .bloodGroup(bloodGroup)
                            .availableCount(available)
                            .reservedCount(reserved)
                            .totalCount(total)
                            .build());
                }
            }
        }
        
        return inventory;
    }

    @Transactional(readOnly = true)
    public long countByStatus(BloodComponent.ComponentStatus status) {
        return componentRepository.countByStatus(status);
    }

    @Transactional(readOnly = true)
    public long countAvailableByBloodGroup(Donor.BloodGroup bloodGroup) {
        return componentRepository.countAvailableByBloodGroup(bloodGroup);
    }

    @Transactional(readOnly = true)
    public long countAvailableByComponentType(Long componentTypeId) {
        return componentRepository.countAvailableByComponentType(componentTypeId);
    }

    // Helper methods

    private void validateComponentStatusTransition(BloodComponent.ComponentStatus from, 
                                                   BloodComponent.ComponentStatus to) {
        if (from == to) {
            throw new BadRequestException("Component is already in " + to + " status");
        }

        // Cannot change from terminal states
        if (from == BloodComponent.ComponentStatus.ISSUED || from == BloodComponent.ComponentStatus.DISCARDED) {
            throw new BadRequestException("Cannot change status from " + from);
        }

        // EXPIRED should lead to DISCARDED
        if (from == BloodComponent.ComponentStatus.EXPIRED && to != BloodComponent.ComponentStatus.DISCARDED) {
            throw new BadRequestException("Expired component must be discarded");
        }
    }

    private BloodComponentDTO convertToDTO(BloodComponent component) {
        int daysUntilExpiry = (int) ChronoUnit.DAYS.between(LocalDate.now(), component.getExpiryDate());

        return BloodComponentDTO.builder()
                .componentId(component.getComponentId())
                .bloodUnitId(component.getBloodUnit().getBloodUnitId())
                .bloodUnitBarcode(component.getBloodUnit().getBarcode())
                .componentTypeId(component.getComponentType().getComponentTypeId())
                .componentTypeName(component.getComponentType().getName())
                .componentCode(component.getComponentCode())
                .bloodGroup(component.getBloodGroup())
                .rhFactor(component.getRhFactor())
                .volumeMl(component.getVolumeMl())
                .separationDate(component.getSeparationDate())
                .separationTime(component.getSeparationTime())
                .expiryDate(component.getExpiryDate())
                .status(component.getStatus())
                .notes(component.getNotes())
                .createdAt(component.getCreatedAt())
                .updatedAt(component.getUpdatedAt())
                .createdByUsername(component.getCreatedBy().getUsername())
                .daysUntilExpiry(daysUntilExpiry)
                .build();
    }
}
