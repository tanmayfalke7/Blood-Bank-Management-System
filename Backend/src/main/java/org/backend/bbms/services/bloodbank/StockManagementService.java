package org.backend.bbms.services.bloodbank;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.Utils.BloodGroupUtil;
import org.backend.bbms.DTO.bloodbank.*;
import org.backend.bbms.entity.*;
import org.backend.bbms.exception.BadRequestException;
import org.backend.bbms.exception.ResourceNotFoundException;
import org.backend.bbms.repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class StockManagementService {

    private final BloodUnitRepository bloodUnitRepository;
    private final BloodComponentRepository componentRepository;
    private final StockThresholdRepository thresholdRepository;
    private final StockMovementRepository movementRepository;
    private final StockAlertRepository alertRepository;
    private final ComponentTypeRepository componentTypeRepository;
    private final BloodInventorySyncService inventorySyncService;

    @Transactional(readOnly = true)
    public StockDashboardDTO getStockDashboard() {
        log.info("Fetching stock dashboard data");

        // Count blood units
        long totalAvailable = bloodUnitRepository.countByStatus(BloodUnit.BloodUnitStatus.AVAILABLE);
        long totalReserved = bloodUnitRepository.countByStatus(BloodUnit.BloodUnitStatus.RESERVED);
        long totalExpired = bloodUnitRepository.countByStatus(BloodUnit.BloodUnitStatus.EXPIRED);

        // Count components
        long componentsAvailable = componentRepository.countByStatus(BloodComponent.ComponentStatus.AVAILABLE);

        // Expiring units
        LocalDate in7Days = LocalDate.now().plusDays(7);
        LocalDate in30Days = LocalDate.now().plusDays(30);
        long expiringIn7 = bloodUnitRepository.findExpiringUnits(in7Days).size() +
                          componentRepository.findExpiringComponents(in7Days).size();
        long expiringIn30 = bloodUnitRepository.findExpiringUnits(in30Days).size() +
                           componentRepository.findExpiringComponents(in30Days).size();

        // Alerts
        long activeAlerts = alertRepository.countUnacknowledged();
        long criticalAlerts = alertRepository.countCriticalUnacknowledged();

        // Blood units by group
        Map<String, Long> unitsByGroup = new HashMap<>();
        for (Donor.BloodGroup group : Donor.BloodGroup.values()) {
            long count = bloodUnitRepository.countAvailableByBloodGroup(group);
            unitsByGroup.put(group.name(), count);
        }

        // Components by type
        Map<String, Long> componentsByType = new HashMap<>();
        List<ComponentType> types = componentTypeRepository.findAllActive();
        for (ComponentType type : types) {
            long count = componentRepository.countAvailableByComponentType(type.getComponentTypeId());
            componentsByType.put(type.getName(), count);
        }

        // Recent alerts
        List<StockAlertDTO> recentAlerts = alertRepository.findUnacknowledgedAlerts().stream()
                .limit(10)
                .map(this::convertAlertToDTO)
                .collect(Collectors.toList());

        // Stock summary
        List<StockSummaryDTO> stockSummary = getStockSummary();

        return StockDashboardDTO.builder()
                .totalBloodUnitsAvailable(totalAvailable)
                .totalComponentsAvailable(componentsAvailable)
                .totalUnitsReserved(totalReserved)
                .totalUnitsExpired(totalExpired)
                .unitsExpiringIn7Days(expiringIn7)
                .unitsExpiringIn30Days(expiringIn30)
                .activeAlertsCount((int) activeAlerts)
                .criticalAlertsCount((int) criticalAlerts)
                .bloodUnitsByGroup(unitsByGroup)
                .componentsByType(componentsByType)
                .recentAlerts(recentAlerts)
                .stockSummary(stockSummary)
                .build();
    }

    @Transactional(readOnly = true)
    public List<StockSummaryDTO> getStockSummary() {
        log.info("Fetching stock summary");
        List<StockSummaryDTO> summary = new ArrayList<>();

        // Whole blood units summary
        for (Donor.BloodGroup group : Donor.BloodGroup.values()) {
            long available = bloodUnitRepository.countAvailableByBloodGroup(group);
            long reserved = bloodUnitRepository.findByBloodGroupAndStatus(group, BloodUnit.BloodUnitStatus.RESERVED).size();
            long issued = bloodUnitRepository.findByBloodGroupAndStatus(group, BloodUnit.BloodUnitStatus.ISSUED).size();

            Optional<StockThreshold> threshold = thresholdRepository.findByBloodGroupAndComponentTypeIsNull(group);
            
            String stockStatus = "OK";
            Integer minUnits = null;
            Integer critUnits = null;
            
            if (threshold.isPresent()) {
                minUnits = threshold.get().getMinimumUnits();
                critUnits = threshold.get().getCriticalUnits();
                if (available <= critUnits) {
                    stockStatus = "CRITICAL";
                } else if (available <= minUnits) {
                    stockStatus = "LOW";
                }
            }

            summary.add(StockSummaryDTO.builder()
                    .bloodGroup(group)
                    .componentTypeName("Whole Blood")
                    .availableCount(available)
                    .reservedCount(reserved)
                    .issuedCount(issued)
                    .totalCount(available + reserved + issued)
                    .minimumUnits(minUnits)
                    .criticalUnits(critUnits)
                    .stockStatus(stockStatus)
                    .build());
        }

        // Components summary
        List<ComponentType> types = componentTypeRepository.findAllActive();
        for (ComponentType type : types) {
            for (Donor.BloodGroup group : Donor.BloodGroup.values()) {
                long available = componentRepository.findByComponentTypeAndStatus(
                        type.getComponentTypeId(), BloodComponent.ComponentStatus.AVAILABLE).stream()
                        .filter(c -> c.getBloodGroup() == group)
                        .count();
                
                long reserved = componentRepository.findByComponentTypeAndStatus(
                        type.getComponentTypeId(), BloodComponent.ComponentStatus.RESERVED).stream()
                        .filter(c -> c.getBloodGroup() == group)
                        .count();
                
                long issued = componentRepository.findByComponentTypeAndStatus(
                        type.getComponentTypeId(), BloodComponent.ComponentStatus.ISSUED).stream()
                        .filter(c -> c.getBloodGroup() == group)
                        .count();

                if (available + reserved + issued == 0) continue;

                Optional<StockThreshold> threshold = thresholdRepository
                        .findByBloodGroupAndComponentTypeComponentTypeId(group, type.getComponentTypeId());
                
                String stockStatus = "OK";
                Integer minUnits = null;
                Integer critUnits = null;
                
                if (threshold.isPresent()) {
                    minUnits = threshold.get().getMinimumUnits();
                    critUnits = threshold.get().getCriticalUnits();
                    if (available <= critUnits) {
                        stockStatus = "CRITICAL";
                    } else if (available <= minUnits) {
                        stockStatus = "LOW";
                    }
                }

                summary.add(StockSummaryDTO.builder()
                        .bloodGroup(group)
                        .componentTypeName(type.getName())
                        .availableCount(available)
                        .reservedCount(reserved)
                        .issuedCount(issued)
                        .totalCount(available + reserved + issued)
                        .minimumUnits(minUnits)
                        .criticalUnits(critUnits)
                        .stockStatus(stockStatus)
                        .build());
            }
        }

        return summary;
    }

    @Transactional
    public StockMovementDTO recordStockMovement(StockMovementDTO dto, User currentUser) {
        log.info("Recording stock movement: {}", dto.getMovementType());

        // Validate that either blood unit or component is specified
        if (dto.getBloodUnitId() == null && dto.getComponentId() == null) {
            throw new BadRequestException("Either blood unit ID or component ID must be specified");
        }

        BloodUnit bloodUnit = null;
        BloodComponent component = null;

        if (dto.getBloodUnitId() != null) {
            bloodUnit = bloodUnitRepository.findById(dto.getBloodUnitId())
                    .orElseThrow(() -> new ResourceNotFoundException("Blood unit not found"));
        }

        if (dto.getComponentId() != null) {
            component = componentRepository.findById(dto.getComponentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Component not found"));
        }

        StockMovement movement = StockMovement.builder()
                .movementType(dto.getMovementType())
                .bloodUnit(bloodUnit)
                .component(component)
                .quantity(dto.getQuantity())
                .movementDate(dto.getMovementDate())
                .movementTime(dto.getMovementTime())
                .reason(dto.getReason())
                .referenceId(dto.getReferenceId())
                .performedBy(currentUser)
                .notes(dto.getNotes())
                .build();

        StockMovement saved = movementRepository.save(movement);
        log.info("Stock movement recorded with ID: {}", saved.getMovementId());

        return convertMovementToDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<StockMovementDTO> getStockMovements(LocalDate startDate, LocalDate endDate) {
        log.info("Fetching stock movements from {} to {}", startDate, endDate);
        return movementRepository.findByMovementDateRange(startDate, endDate).stream()
                .map(this::convertMovementToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void checkAndGenerateAlerts() {
        log.info("Checking stock levels and generating alerts");

        // Check whole blood units
        for (Donor.BloodGroup group : Donor.BloodGroup.values()) {
            Optional<StockThreshold> threshold = thresholdRepository.findByBloodGroupAndComponentTypeIsNull(group);
            if (threshold.isPresent()) {
                long available = bloodUnitRepository.countAvailableByBloodGroup(group);
                checkStockLevel(group, null, available, threshold.get());
            }
        }

        // Check components
        List<ComponentType> types = componentTypeRepository.findAllActive();
        for (ComponentType type : types) {
            for (Donor.BloodGroup group : Donor.BloodGroup.values()) {
                Optional<StockThreshold> threshold = thresholdRepository
                        .findByBloodGroupAndComponentTypeComponentTypeId(group, type.getComponentTypeId());
                if (threshold.isPresent()) {
                    long available = componentRepository.countAvailableByComponentType(type.getComponentTypeId());
                    checkStockLevel(group, type, available, threshold.get());
                }
            }
        }

        log.info("Alert generation completed");
    }

    private void checkStockLevel(Donor.BloodGroup group, ComponentType type, long available, StockThreshold threshold) {
        String itemName = type == null ? "Whole Blood" : type.getName();
        
        if (available <= threshold.getCriticalUnits()) {
            createAlert(StockAlert.AlertType.CRITICAL_STOCK, group, type,
                    String.format("CRITICAL: %s %s stock is at %d units (Critical level: %d)",
                            itemName, group.name(), available, threshold.getCriticalUnits()),
                    StockAlert.Severity.CRITICAL);
        } else if (available <= threshold.getMinimumUnits()) {
            createAlert(StockAlert.AlertType.LOW_STOCK, group, type,
                    String.format("LOW: %s %s stock is at %d units (Minimum level: %d)",
                            itemName, group.name(), available, threshold.getMinimumUnits()),
                    StockAlert.Severity.WARNING);
        }
    }

    private void createAlert(StockAlert.AlertType type, Donor.BloodGroup group, ComponentType componentType,
                           String message, StockAlert.Severity severity) {
        StockAlert alert = StockAlert.builder()
                .alertType(type)
                .bloodGroup(group)
                .componentType(componentType)
                .alertMessage(message)
                .severity(severity)
                .isAcknowledged(false)
                .build();
        alertRepository.save(alert);
        log.info("Alert created: {}", message);
    }

    // Helper methods
    private StockAlertDTO convertAlertToDTO(StockAlert alert) {
        return StockAlertDTO.builder()
                .alertId(alert.getAlertId())
                .alertType(alert.getAlertType())
                .bloodGroup(alert.getBloodGroup())
                .componentTypeId(alert.getComponentType() != null ? alert.getComponentType().getComponentTypeId() : null)
                .componentTypeName(alert.getComponentType() != null ? alert.getComponentType().getName() : null)
                .alertMessage(alert.getAlertMessage())
                .severity(alert.getSeverity())
                .isAcknowledged(alert.getIsAcknowledged())
                .acknowledgedBy(alert.getAcknowledgedBy() != null ? alert.getAcknowledgedBy().getUserId() : null)
                .acknowledgedByUsername(alert.getAcknowledgedBy() != null ? alert.getAcknowledgedBy().getUsername() : null)
                .acknowledgedAt(alert.getAcknowledgedAt())
                .createdAt(alert.getCreatedAt())
                .build();
    }

    private StockMovementDTO convertMovementToDTO(StockMovement movement) {
        return StockMovementDTO.builder()
                .movementId(movement.getMovementId())
                .movementType(movement.getMovementType())
                .bloodUnitId(movement.getBloodUnit() != null ? movement.getBloodUnit().getBloodUnitId() : null)
                .bloodUnitBarcode(movement.getBloodUnit() != null ? movement.getBloodUnit().getBarcode() : null)
                .componentId(movement.getComponent() != null ? movement.getComponent().getComponentId() : null)
                .componentCode(movement.getComponent() != null ? movement.getComponent().getComponentCode() : null)
                .quantity(movement.getQuantity())
                .movementDate(movement.getMovementDate())
                .movementTime(movement.getMovementTime())
                .reason(movement.getReason())
                .referenceId(movement.getReferenceId())
                .performedBy(movement.getPerformedBy().getUserId())
                .performedByUsername(movement.getPerformedBy().getUsername())
                .notes(movement.getNotes())
                .createdAt(movement.getCreatedAt())
                .build();
    }

    /**
     * Get available units for a blood group (for hospital request service)
     * Counts both whole blood units and components
     */
    @Transactional(readOnly = true)
    public int getAvailableUnits(String bloodGroupStr) {
        return getAvailableUnits(bloodGroupStr, "WHOLE_BLOOD");
    }

    @Transactional(readOnly = true)
    public int getAvailableUnits(String bloodGroupStr, String componentTypeName) {
        try {
            Donor.BloodGroup bloodGroup = BloodGroupUtil.parse(bloodGroupStr);
            String normalizedComponentType = normalizeComponentType(componentTypeName);

            if ("WHOLE_BLOOD".equals(normalizedComponentType)) {
                return (int) bloodUnitRepository.countAvailableByBloodGroup(bloodGroup);
            }

            ComponentType componentType = resolveComponentType(normalizedComponentType);
            if (componentType == null) {
                log.warn("Component type {} not configured in database", normalizedComponentType);
                return 0;
            }

            return (int) componentRepository
                    .findByBloodGroupAndComponentType_ComponentTypeIdAndStatusOrderByExpiryDateAsc(
                            bloodGroup,
                            componentType.getComponentTypeId(),
                            BloodComponent.ComponentStatus.AVAILABLE
                    )
                    .size();
        } catch (BadRequestException e) {
            log.error("Invalid blood group: {}", bloodGroupStr);
            return 0;
        }
    }

    /**
     * Issue blood for hospital request
     * Marks blood units as ISSUED and records stock movement
     */
    @Transactional
    public void issueBlood(String bloodGroupStr, int unitsRequested, String referenceNote) {
        issueBlood(bloodGroupStr, unitsRequested, "WHOLE_BLOOD", referenceNote);
    }

    @Transactional
    public void issueBlood(String bloodGroupStr, int unitsRequested, String componentTypeName, String referenceNote) {
        log.info("Issuing blood: {} units of {}", unitsRequested, bloodGroupStr);
        
        Donor.BloodGroup bloodGroup = BloodGroupUtil.parse(bloodGroupStr);
        String normalizedComponentType = normalizeComponentType(componentTypeName);

        if ("WHOLE_BLOOD".equals(normalizedComponentType)) {
            issueWholeBlood(bloodGroup, unitsRequested, referenceNote);
        } else {
            issueComponents(bloodGroup, unitsRequested, normalizedComponentType, referenceNote);
        }

        // Check and generate alerts after issuing
        checkAndGenerateAlerts();
        
        log.info("Successfully issued {} units of {}", unitsRequested, bloodGroupStr);
    }

    private void issueWholeBlood(Donor.BloodGroup bloodGroup, int unitsRequested, String referenceNote) {
        List<BloodUnit> availableUnits = bloodUnitRepository
                .findByBloodGroupAndStatus(bloodGroup, BloodUnit.BloodUnitStatus.AVAILABLE);
        availableUnits.sort(Comparator.comparing(BloodUnit::getExpiryDate));

        if (availableUnits.size() < unitsRequested) {
            throw new BadRequestException(
                    String.format("Insufficient stock. Available: %d, Requested: %d",
                            availableUnits.size(), unitsRequested));
        }

        for (int i = 0; i < unitsRequested; i++) {
            BloodUnit unit = availableUnits.get(i);
            BloodUnit.BloodUnitStatus oldStatus = unit.getStatus();
            unit.setStatus(BloodUnit.BloodUnitStatus.ISSUED);
            BloodUnit updatedUnit = bloodUnitRepository.save(unit);
            inventorySyncService.syncStatusChange(updatedUnit, oldStatus, BloodUnit.BloodUnitStatus.ISSUED);
            log.info("Blood unit issued: {} ({})", unit.getBarcode(), referenceNote);
        }
    }

    private void issueComponents(Donor.BloodGroup bloodGroup,
                                 int unitsRequested,
                                 String componentTypeName,
                                 String referenceNote) {
        ComponentType componentType = resolveComponentType(componentTypeName);
        if (componentType == null) {
            throw new BadRequestException("Component type not configured: " + componentTypeName);
        }

        List<BloodComponent> availableComponents =
                componentRepository.findByBloodGroupAndComponentType_ComponentTypeIdAndStatusOrderByExpiryDateAsc(
                        bloodGroup,
                        componentType.getComponentTypeId(),
                        BloodComponent.ComponentStatus.AVAILABLE
                );

        if (availableComponents.size() < unitsRequested) {
            throw new BadRequestException(
                    String.format("Insufficient %s stock. Available: %d, Requested: %d",
                            componentType.getName(), availableComponents.size(), unitsRequested));
        }

        for (int i = 0; i < unitsRequested; i++) {
            BloodComponent component = availableComponents.get(i);
            component.setStatus(BloodComponent.ComponentStatus.ISSUED);
            componentRepository.save(component);
            log.info("Blood component issued: {} ({})", component.getComponentCode(), referenceNote);
        }
    }

    private ComponentType resolveComponentType(String componentTypeName) {
        String normalized = normalizeComponentType(componentTypeName);
        if ("WHOLE_BLOOD".equals(normalized)) {
            return null;
        }

        return componentTypeRepository.findAllActive().stream()
                .filter(type -> matchesComponentType(type.getName(), normalized))
                .findFirst()
                .orElse(null);
    }

    private boolean matchesComponentType(String configuredName, String requestedName) {
        String normalizedConfigured = configuredName == null
                ? ""
                : configuredName.trim().toUpperCase().replace(' ', '_').replace('-', '_');
        return normalizedConfigured.equals(requestedName)
                || ("PACKED_RED_CELLS".equals(normalizedConfigured) && "RBC".equals(requestedName))
                || ("RED_BLOOD_CELLS".equals(normalizedConfigured) && "RBC".equals(requestedName))
                || ("FRESH_FROZEN_PLASMA".equals(normalizedConfigured) && "PLASMA".equals(requestedName));
    }

    private String normalizeComponentType(String componentTypeName) {
        if (componentTypeName == null || componentTypeName.trim().isEmpty()) {
            return "WHOLE_BLOOD";
        }
        return componentTypeName.trim().toUpperCase().replace(' ', '_').replace('-', '_');
    }
}
