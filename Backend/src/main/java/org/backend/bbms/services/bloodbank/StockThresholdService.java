package org.backend.bbms.services.bloodbank;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.bloodbank.StockThresholdDTO;
import org.backend.bbms.entity.ComponentType;
import org.backend.bbms.entity.StockThreshold;
import org.backend.bbms.exception.BadRequestException;
import org.backend.bbms.exception.ResourceNotFoundException;
import org.backend.bbms.repositories.ComponentTypeRepository;
import org.backend.bbms.repositories.StockThresholdRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class StockThresholdService {

    private final StockThresholdRepository thresholdRepository;
    private final ComponentTypeRepository componentTypeRepository;

    @Transactional
    public StockThresholdDTO createThreshold(StockThresholdDTO dto) {
        log.info("Creating stock threshold for {} - {}", dto.getBloodGroup(), 
                dto.getComponentTypeId() != null ? "Component" : "Whole Blood");

        // Validate critical units < minimum units
        if (dto.getCriticalUnits() >= dto.getMinimumUnits()) {
            throw new BadRequestException("Critical units must be less than minimum units");
        }

        // Check if threshold already exists
        if (dto.getComponentTypeId() != null) {
            if (thresholdRepository.findByBloodGroupAndComponentTypeComponentTypeId(
                    dto.getBloodGroup(), dto.getComponentTypeId()).isPresent()) {
                throw new BadRequestException("Threshold already exists for this blood group and component type");
            }
        } else {
            if (thresholdRepository.findByBloodGroupAndComponentTypeIsNull(dto.getBloodGroup()).isPresent()) {
                throw new BadRequestException("Threshold already exists for this blood group (whole blood)");
            }
        }

        ComponentType componentType = null;
        if (dto.getComponentTypeId() != null) {
            componentType = componentTypeRepository.findById(dto.getComponentTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Component type not found"));
        }

        StockThreshold threshold = StockThreshold.builder()
                .bloodGroup(dto.getBloodGroup())
                .componentType(componentType)
                .minimumUnits(dto.getMinimumUnits())
                .criticalUnits(dto.getCriticalUnits())
                .build();

        StockThreshold saved = thresholdRepository.save(threshold);
        log.info("Stock threshold created with ID: {}", saved.getThresholdId());
        return convertToDTO(saved);
    }

    @Transactional(readOnly = true)
    public StockThresholdDTO getThresholdById(Long id) {
        log.info("Fetching threshold with ID: {}", id);
        StockThreshold threshold = thresholdRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Threshold not found with id: " + id));
        return convertToDTO(threshold);
    }

    @Transactional(readOnly = true)
    public List<StockThresholdDTO> getAllThresholds() {
        log.info("Fetching all thresholds");
        return thresholdRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StockThresholdDTO> getWholeBloodThresholds() {
        log.info("Fetching whole blood thresholds");
        return thresholdRepository.findAllWholeBloodThresholds().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StockThresholdDTO> getComponentThresholds(Long componentTypeId) {
        log.info("Fetching thresholds for component type: {}", componentTypeId);
        return thresholdRepository.findAllByComponentType(componentTypeId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public StockThresholdDTO updateThreshold(Long id, StockThresholdDTO dto) {
        log.info("Updating threshold with ID: {}", id);

        StockThreshold threshold = thresholdRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Threshold not found with id: " + id));

        // Validate critical units < minimum units
        if (dto.getCriticalUnits() >= dto.getMinimumUnits()) {
            throw new BadRequestException("Critical units must be less than minimum units");
        }

        threshold.setMinimumUnits(dto.getMinimumUnits());
        threshold.setCriticalUnits(dto.getCriticalUnits());

        StockThreshold updated = thresholdRepository.save(threshold);
        log.info("Threshold updated successfully");
        return convertToDTO(updated);
    }

    @Transactional
    public void deleteThreshold(Long id) {
        log.info("Deleting threshold with ID: {}", id);
        if (!thresholdRepository.existsById(id)) {
            throw new ResourceNotFoundException("Threshold not found with id: " + id);
        }
        thresholdRepository.deleteById(id);
        log.info("Threshold deleted successfully");
    }

    private StockThresholdDTO convertToDTO(StockThreshold threshold) {
        return StockThresholdDTO.builder()
                .thresholdId(threshold.getThresholdId())
                .bloodGroup(threshold.getBloodGroup())
                .componentTypeId(threshold.getComponentType() != null ? 
                        threshold.getComponentType().getComponentTypeId() : null)
                .componentTypeName(threshold.getComponentType() != null ? 
                        threshold.getComponentType().getName() : "Whole Blood")
                .minimumUnits(threshold.getMinimumUnits())
                .criticalUnits(threshold.getCriticalUnits())
                .createdAt(threshold.getCreatedAt())
                .updatedAt(threshold.getUpdatedAt())
                .build();
    }
}
