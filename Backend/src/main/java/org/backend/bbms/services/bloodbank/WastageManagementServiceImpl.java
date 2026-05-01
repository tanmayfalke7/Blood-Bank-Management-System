package org.backend.bbms.services.bloodbank;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.bloodbank.*;
import org.backend.bbms.entity.*;
import org.backend.bbms.exception.BadRequestException;
import org.backend.bbms.exception.ResourceNotFoundException;
import org.backend.bbms.repositories.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WastageManagementServiceImpl implements WastageManagementService {

    private final WastageRecordRepository wastageRecordRepository;
    private final BloodUnitRepository bloodUnitRepository;
    private final BloodComponentRepository bloodComponentRepository;
    private final ComponentTypeRepository componentTypeRepository;
    private final UserRepository userRepository;
    private final BloodInventorySyncService inventorySyncService;

    @Override
    @Transactional
    public WastageRecordDTO recordWastage(WastageRecordCreateDTO dto, Long userId) {
        log.info("Recording wastage: {}", dto);
        
        // Validation
        validateWastageRequest(dto);
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        
        WastageRecord wastageRecord = new WastageRecord();
        
        // Set blood unit or component
        if (dto.getBloodUnitId() != null) {
            BloodUnit bloodUnit = bloodUnitRepository.findById(dto.getBloodUnitId())
                .orElseThrow(() -> new ResourceNotFoundException("Blood unit not found with id: " + dto.getBloodUnitId()));
            wastageRecord.setBloodUnit(bloodUnit);
            
            // Update blood unit status to DISCARDED
            BloodUnit.BloodUnitStatus oldStatus = bloodUnit.getStatus();
            bloodUnit.setStatus(BloodUnit.BloodUnitStatus.DISCARDED);
            BloodUnit updatedUnit = bloodUnitRepository.save(bloodUnit);
            inventorySyncService.syncStatusChange(updatedUnit, oldStatus, BloodUnit.BloodUnitStatus.DISCARDED);
        } else if (dto.getComponentId() != null) {
            BloodComponent component = bloodComponentRepository.findById(dto.getComponentId())
                .orElseThrow(() -> new ResourceNotFoundException("Component not found with id: " + dto.getComponentId()));
            wastageRecord.setComponent(component);
            
            // Update component status to DISCARDED
            component.setStatus(BloodComponent.ComponentStatus.DISCARDED);
            bloodComponentRepository.save(component);
        }
        
        wastageRecord.setWastageReason(WastageRecord.WastageReason.valueOf(dto.getWastageReason()));
        wastageRecord.setWastageDate(dto.getWastageDate());
        wastageRecord.setDisposalMethod(dto.getDisposalMethod());
        wastageRecord.setDisposalDate(dto.getDisposalDate());
        wastageRecord.setQuantityMl(dto.getQuantityMl());
        wastageRecord.setDisposedBy(user);
        wastageRecord.setNotes(dto.getNotes());
        
        // Calculate cost if not provided
        if (dto.getCostValue() != null) {
            wastageRecord.setCostValue(dto.getCostValue());
        } else {
            wastageRecord.setCostValue(calculateWastageCost(dto));
        }
        
        WastageRecord saved = wastageRecordRepository.save(wastageRecord);
        log.info("Wastage recorded successfully with ID: {}", saved.getWastageId());
        
        return convertToDTO(saved);
    }

    @Override
    public Page<WastageRecordDTO> getWastageRecords(String reason, LocalDate startDate, LocalDate endDate, Pageable pageable) {
        log.debug("Fetching wastage records - reason: {}, startDate: {}, endDate: {}", reason, startDate, endDate);
        
        Page<WastageRecord> records;
        
        if (reason != null && startDate != null && endDate != null) {
            WastageRecord.WastageReason wastageReason = WastageRecord.WastageReason.valueOf(reason);
            records = wastageRecordRepository.findByWastageReasonAndWastageDateBetween(wastageReason, startDate, endDate, pageable);
        } else if (startDate != null && endDate != null) {
            records = wastageRecordRepository.findByWastageDateBetween(startDate, endDate, pageable);
        } else if (reason != null) {
            WastageRecord.WastageReason wastageReason = WastageRecord.WastageReason.valueOf(reason);
            records = wastageRecordRepository.findByWastageReason(wastageReason, pageable);
        } else {
            records = wastageRecordRepository.findAll(pageable);
        }
        
        return records.map(this::convertToDTO);
    }

    @Override
    public WastageRecordDTO getWastageById(Long wastageId) {
        log.debug("Fetching wastage record with ID: {}", wastageId);
        
        WastageRecord wastageRecord = wastageRecordRepository.findById(wastageId)
            .orElseThrow(() -> new ResourceNotFoundException("Wastage record not found with id: " + wastageId));
        
        return convertToDTO(wastageRecord);
    }

    @Override
    @Transactional
    public WastageRecordDTO updateWastage(Long wastageId, WastageRecordCreateDTO dto) {
        log.info("Updating wastage record with ID: {}", wastageId);
        
        WastageRecord wastageRecord = wastageRecordRepository.findById(wastageId)
            .orElseThrow(() -> new ResourceNotFoundException("Wastage record not found with id: " + wastageId));
        
        // Update fields
        wastageRecord.setWastageReason(WastageRecord.WastageReason.valueOf(dto.getWastageReason()));
        wastageRecord.setWastageDate(dto.getWastageDate());
        wastageRecord.setDisposalMethod(dto.getDisposalMethod());
        wastageRecord.setDisposalDate(dto.getDisposalDate());
        wastageRecord.setQuantityMl(dto.getQuantityMl());
        wastageRecord.setNotes(dto.getNotes());
        
        if (dto.getCostValue() != null) {
            wastageRecord.setCostValue(dto.getCostValue());
        }
        
        WastageRecord updated = wastageRecordRepository.save(wastageRecord);
        log.info("Wastage record updated successfully");
        
        return convertToDTO(updated);
    }

    @Override
    public WastageAnalyticsDTO getWastageAnalytics(LocalDate startDate, LocalDate endDate) {
        log.info("Fetching wastage analytics from {} to {}", startDate, endDate);
        
        Long totalRecords = wastageRecordRepository.countByDateRange(startDate, endDate);
        Integer totalQuantity = wastageRecordRepository.sumQuantityByDateRange(startDate, endDate);
        BigDecimal totalCost = wastageRecordRepository.sumCostByDateRange(startDate, endDate);
        
        // Calculate average wastage per day
        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        Double averagePerDay = BigDecimal.valueOf(totalRecords)
            .divide(BigDecimal.valueOf(daysBetween), 2, RoundingMode.HALF_UP)
            .doubleValue();
        
        return WastageAnalyticsDTO.builder()
            .startDate(startDate)
            .endDate(endDate)
            .totalWastageRecords(totalRecords.intValue())
            .totalQuantityMl(totalQuantity)
            .totalCost(totalCost)
            .averageWastagePerDay(averagePerDay)
            .build();
    }

    @Override
    public List<WastageByReasonDTO> getWastageByReason(LocalDate startDate, LocalDate endDate) {
        log.info("Fetching wastage by reason from {} to {}", startDate, endDate);
        
        List<Object[]> results = wastageRecordRepository.groupByReason(startDate, endDate);
        
        return results.stream()
            .map(row -> WastageByReasonDTO.builder()
                .reason(row[0].toString())
                .count(((Number) row[1]).longValue())
                .totalQuantityMl(((Number) row[2]).intValue())
                .totalCost((BigDecimal) row[3])
                .build())
            .collect(Collectors.toList());
    }

    @Override
    public List<WastageByBloodGroupDTO> getWastageByBloodGroup(LocalDate startDate, LocalDate endDate) {
        log.info("Fetching wastage by blood group from {} to {}", startDate, endDate);
        
        List<Object[]> results = wastageRecordRepository.groupByBloodGroup(startDate, endDate);
        
        return results.stream()
            .map(row -> WastageByBloodGroupDTO.builder()
                .bloodGroup(row[0] != null ? row[0].toString() : "UNKNOWN")
                .count(((Number) row[1]).longValue())
                .totalQuantityMl(((Number) row[2]).intValue())
                .totalCost((BigDecimal) row[3])
                .build())
            .collect(Collectors.toList());
    }

    @Override
    public List<WastageByComponentDTO> getWastageByComponentType(LocalDate startDate, LocalDate endDate) {
        log.info("Fetching wastage by component type from {} to {}", startDate, endDate);
        
        List<Object[]> results = wastageRecordRepository.groupByComponentType(startDate, endDate);
        
        return results.stream()
            .map(row -> WastageByComponentDTO.builder()
                .componentType(row[0].toString())
                .count(((Number) row[1]).longValue())
                .totalQuantityMl(((Number) row[2]).intValue())
                .totalCost((BigDecimal) row[3])
                .build())
            .collect(Collectors.toList());
    }

    @Override
    public List<WastageTrendDTO> getWastageTrends(LocalDate startDate, LocalDate endDate) {
        log.info("Fetching wastage trends from {} to {}", startDate, endDate);
        
        List<Object[]> results = wastageRecordRepository.getMonthlyTrends(startDate, endDate);
        
        return results.stream()
            .map(row -> WastageTrendDTO.builder()
                .period(row[0].toString())
                .count(((Number) row[1]).longValue())
                .totalQuantityMl(((Number) row[2]).intValue())
                .totalCost((BigDecimal) row[3])
                .build())
            .collect(Collectors.toList());
    }

    @Override
    public BigDecimal getTotalWastageCost(LocalDate startDate, LocalDate endDate) {
        log.info("Calculating total wastage cost from {} to {}", startDate, endDate);
        
        return wastageRecordRepository.sumCostByDateRange(startDate, endDate);
    }

    @Override
    @Transactional
    public void createWastageForExpiredUnit(Long bloodUnitId, Long userId) {
        log.info("Creating wastage record for expired blood unit: {}", bloodUnitId);
        
        BloodUnit bloodUnit = bloodUnitRepository.findById(bloodUnitId)
            .orElseThrow(() -> new ResourceNotFoundException("Blood unit not found with id: " + bloodUnitId));
        
        WastageRecordCreateDTO dto = new WastageRecordCreateDTO();
        dto.setBloodUnitId(bloodUnitId);
        dto.setWastageReason("EXPIRED");
        dto.setWastageDate(LocalDate.now());
        dto.setQuantityMl(bloodUnit.getVolumeMl());
        dto.setNotes("Auto-generated wastage record for expired blood unit");
        
        recordWastage(dto, userId);
    }

    @Override
    @Transactional
    public void createWastageForExpiredComponent(Long componentId, Long userId) {
        log.info("Creating wastage record for expired component: {}", componentId);
        
        BloodComponent component = bloodComponentRepository.findById(componentId)
            .orElseThrow(() -> new ResourceNotFoundException("Component not found with id: " + componentId));
        
        WastageRecordCreateDTO dto = new WastageRecordCreateDTO();
        dto.setComponentId(componentId);
        dto.setWastageReason("EXPIRED");
        dto.setWastageDate(LocalDate.now());
        dto.setQuantityMl(component.getVolumeMl());
        dto.setNotes("Auto-generated wastage record for expired component");
        
        recordWastage(dto, userId);
    }

    // Helper methods
    
    private void validateWastageRequest(WastageRecordCreateDTO dto) {
        // Either bloodUnitId or componentId must be provided (not both)
        if (dto.getBloodUnitId() == null && dto.getComponentId() == null) {
            throw new BadRequestException("Either bloodUnitId or componentId must be provided");
        }
        if (dto.getBloodUnitId() != null && dto.getComponentId() != null) {
            throw new BadRequestException("Cannot provide both bloodUnitId and componentId");
        }
        
        // Wastage date cannot be in the future
        if (dto.getWastageDate().isAfter(LocalDate.now())) {
            throw new BadRequestException("Wastage date cannot be in the future");
        }
        
        // Disposal date must be >= wastage date
        if (dto.getDisposalDate() != null && dto.getDisposalDate().isBefore(dto.getWastageDate())) {
            throw new BadRequestException("Disposal date must be on or after wastage date");
        }
        
        // Quantity must be positive
        if (dto.getQuantityMl() <= 0) {
            throw new BadRequestException("Quantity must be positive");
        }
    }

    private BigDecimal calculateWastageCost(WastageRecordCreateDTO dto) {
        if (dto.getBloodUnitId() != null) {
            // Whole blood: ₹500 per unit
            return new BigDecimal("500.00");
        } else if (dto.getComponentId() != null) {
            BloodComponent component = bloodComponentRepository.findById(dto.getComponentId())
                .orElseThrow(() -> new ResourceNotFoundException("Component not found"));
            
            ComponentType componentType = component.getComponentType();
            String typeName = componentType.getName().toUpperCase();
            
            // Component costs
            if (typeName.contains("PRBC") || typeName.contains("RED BLOOD")) {
                return new BigDecimal("400.00");
            } else if (typeName.contains("FFP") || typeName.contains("PLASMA")) {
                return new BigDecimal("300.00");
            } else if (typeName.contains("PLATELET")) {
                return new BigDecimal("600.00");
            } else if (typeName.contains("CRYO")) {
                return new BigDecimal("250.00");
            } else if (typeName.contains("WBC") || typeName.contains("WHITE")) {
                return new BigDecimal("200.00");
            } else {
                return new BigDecimal("350.00"); // Default
            }
        }
        
        return BigDecimal.ZERO;
    }

    private WastageRecordDTO convertToDTO(WastageRecord record) {
        WastageRecordDTO.WastageRecordDTOBuilder builder = WastageRecordDTO.builder()
            .wastageId(record.getWastageId())
            .wastageReason(record.getWastageReason().name())
            .wastageDate(record.getWastageDate())
            .disposalMethod(record.getDisposalMethod())
            .disposalDate(record.getDisposalDate())
            .quantityMl(record.getQuantityMl())
            .disposedBy(record.getDisposedBy().getUserId())
            .disposedByUsername(record.getDisposedBy().getUsername())
            .costValue(record.getCostValue())
            .notes(record.getNotes())
            .createdAt(record.getCreatedAt())
            .updatedAt(record.getUpdatedAt());
        
        if (record.getBloodUnit() != null) {
            builder.bloodUnitId(record.getBloodUnit().getBloodUnitId())
                .bloodUnitBarcode(record.getBloodUnit().getBarcode())
                .bloodGroup(record.getBloodUnit().getBloodGroup().name())
                .referenceType("BLOOD_UNIT");
        } else if (record.getComponent() != null) {
            builder.componentId(record.getComponent().getComponentId())
                .componentCode(record.getComponent().getComponentCode())
                .bloodGroup(record.getComponent().getBloodGroup().name())
                .componentType(record.getComponent().getComponentType().getName())
                .referenceType("COMPONENT");
        }
        
        return builder.build();
    }
}
