package org.backend.bbms.services.bloodbank;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.bloodbank.ExpiryAlertDTO;
import org.backend.bbms.DTO.bloodbank.ExpiryReportDTO;
import org.backend.bbms.DTO.bloodbank.ExpiryStatisticsDTO;
import org.backend.bbms.DTO.bloodbank.FEFORecommendationDTO;
import org.backend.bbms.entity.*;
import org.backend.bbms.repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExpiryManagementServiceImpl implements ExpiryManagementService {

    private final BloodUnitRepository bloodUnitRepository;
    private final BloodComponentRepository componentRepository;
    private final ComponentTypeRepository componentTypeRepository;
    private final StockAlertRepository alertRepository;
    private final BloodUnitHistoryRepository historyRepository;
    private final BloodInventorySyncService inventorySyncService;

    @Override
    public ExpiryReportDTO getUnitsExpiringToday() {
        LocalDate today = LocalDate.now();
        return buildExpiryReport("TODAY", today, today);
    }

    @Override
    public ExpiryReportDTO getUnitsExpiringInDays(int days) {
        LocalDate today = LocalDate.now();
        LocalDate targetDate = today.plusDays(days);
        return buildExpiryReport("CUSTOM", today, targetDate);
    }

    @Override
    public ExpiryReportDTO getUnitsExpiringThisWeek() {
        LocalDate today = LocalDate.now();
        LocalDate weekEnd = today.plusDays(7);
        return buildExpiryReport("WEEK", today, weekEnd);
    }

    @Override
    public ExpiryReportDTO getUnitsExpiringThisMonth() {
        LocalDate today = LocalDate.now();
        LocalDate monthEnd = today.plusDays(30);
        return buildExpiryReport("MONTH", today, monthEnd);
    }

    @Override
    public ExpiryReportDTO getExpiredUnits() {
        LocalDate today = LocalDate.now();
        
        // Get expired blood units
        List<BloodUnit> expiredUnits = bloodUnitRepository.findByExpiryDateBeforeAndStatusNot(
            today, BloodUnit.BloodUnitStatus.DISCARDED
        );
        
        // Get expired components
        List<BloodComponent> expiredComponents = componentRepository.findByExpiryDateBeforeAndStatusNot(
            today, BloodComponent.ComponentStatus.DISCARDED
        );
        
        List<ExpiryAlertDTO> items = new ArrayList<>();
        
        // Add blood units
        for (BloodUnit unit : expiredUnits) {
            items.add(buildExpiryAlertDTO(unit));
        }
        
        // Add components
        for (BloodComponent component : expiredComponents) {
            items.add(buildExpiryAlertDTO(component));
        }
        
        return buildReportFromItems("EXPIRED", items);
    }

    @Override
    @Transactional
    public void processExpiredUnits() {
        log.info("Starting expiry processing job");
        LocalDate today = LocalDate.now();
        int unitsProcessed = 0;
        int componentsProcessed = 0;
        
        // Process expired blood units
        List<BloodUnit> expiredUnits = bloodUnitRepository.findByExpiryDateBeforeAndStatus(
            today, BloodUnit.BloodUnitStatus.AVAILABLE
        );
        
        for (BloodUnit unit : expiredUnits) {
            BloodUnit.BloodUnitStatus oldStatus = unit.getStatus();
            unit.setStatus(BloodUnit.BloodUnitStatus.EXPIRED);
            unit.setUpdatedAt(LocalDateTime.now());
            BloodUnit updatedUnit = bloodUnitRepository.save(unit);
            inventorySyncService.syncStatusChange(updatedUnit, oldStatus, BloodUnit.BloodUnitStatus.EXPIRED);
            
            // Create history record
            BloodUnitHistory history = new BloodUnitHistory();
            history.setBloodUnit(updatedUnit);
            history.setStatusFrom(oldStatus);
            history.setStatusTo(BloodUnit.BloodUnitStatus.EXPIRED);
            history.setChangedAt(LocalDateTime.now());
            history.setNotes("Auto-expired by system");
            historyRepository.save(history);
            
            unitsProcessed++;
            log.debug("Marked blood unit {} as EXPIRED", unit.getBarcode());
        }
        
        // Process expired components
        List<BloodComponent> expiredComponents = componentRepository.findByExpiryDateBeforeAndStatus(
            today, BloodComponent.ComponentStatus.AVAILABLE
        );
        
        for (BloodComponent component : expiredComponents) {
            component.setStatus(BloodComponent.ComponentStatus.EXPIRED);
            component.setUpdatedAt(LocalDateTime.now());
            componentRepository.save(component);
            
            componentsProcessed++;
            log.debug("Marked component {} as EXPIRED", component.getComponentCode());
        }
        
        log.info("Expiry processing completed: {} units, {} components marked as EXPIRED", 
                 unitsProcessed, componentsProcessed);
    }

    @Override
    @Transactional
    public void generateExpiryAlerts() {
        log.info("Starting expiry alert generation");
        LocalDate today = LocalDate.now();
        int alertsGenerated = 0;
        
        // Critical: Expiring in 1-2 days
        LocalDate criticalDate = today.plusDays(2);
        alertsGenerated += generateAlertsForRange(today, criticalDate, "EXPIRY_CRITICAL", "CRITICAL");
        
        // Warning: Expiring in 3-7 days
        LocalDate warningStart = today.plusDays(3);
        LocalDate warningEnd = today.plusDays(7);
        alertsGenerated += generateAlertsForRange(warningStart, warningEnd, "EXPIRY_WARNING", "WARNING");
        
        log.info("Expiry alert generation completed: {} alerts generated", alertsGenerated);
    }

    @Override
    public List<FEFORecommendationDTO> getFEFORecommendations(Donor.BloodGroup bloodGroup, Long componentTypeId, int limit) {
        List<FEFORecommendationDTO> recommendations = new ArrayList<>();
        LocalDate today = LocalDate.now();
        
        if (componentTypeId == null) {
            // Get whole blood units
            List<BloodUnit> units = bloodUnitRepository.findByBloodGroupAndStatusAndIsWholeBloodOrderByExpiryDateAsc(
                bloodGroup, BloodUnit.BloodUnitStatus.AVAILABLE, true
            );
            
            for (BloodUnit unit : units) {
                if (unit.getExpiryDate().isAfter(today)) {
                    recommendations.add(buildFEFORecommendation(unit));
                    if (recommendations.size() >= limit) break;
                }
            }
        } else {
            // Get components
            List<BloodComponent> components = componentRepository
                .findByBloodGroupAndComponentType_ComponentTypeIdAndStatusOrderByExpiryDateAsc(
                    bloodGroup, componentTypeId, BloodComponent.ComponentStatus.AVAILABLE
                );
            
            for (BloodComponent component : components) {
                if (component.getExpiryDate().isAfter(today)) {
                    recommendations.add(buildFEFORecommendation(component));
                    if (recommendations.size() >= limit) break;
                }
            }
        }
        
        return recommendations;
    }

    @Override
    public ExpiryStatisticsDTO getExpiryStatistics(LocalDate startDate, LocalDate endDate) {
        // Convert LocalDate to LocalDateTime for repository queries
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);
        
        // Get expired units in date range
        List<BloodUnit> expiredUnits = bloodUnitRepository.findByStatusAndUpdatedAtBetween(
            BloodUnit.BloodUnitStatus.EXPIRED, 
            startDateTime, 
            endDateTime
        );
        
        List<BloodComponent> expiredComponents = componentRepository.findByStatusAndUpdatedAtBetween(
            BloodComponent.ComponentStatus.EXPIRED,
            startDateTime,
            endDateTime
        );
        
        // Calculate statistics
        int totalVolume = expiredUnits.stream().mapToInt(BloodUnit::getVolumeMl).sum() +
                         expiredComponents.stream().mapToInt(BloodComponent::getVolumeMl).sum();
        
        // Group by blood group
        Map<String, Integer> byBloodGroup = new HashMap<>();
        expiredUnits.forEach(u -> byBloodGroup.merge(u.getBloodGroup().name(), 1, Integer::sum));
        expiredComponents.forEach(c -> byBloodGroup.merge(c.getBloodGroup().name(), 1, Integer::sum));
        
        // Group by component type
        Map<String, Integer> byComponentType = expiredComponents.stream()
            .collect(Collectors.groupingBy(
                c -> c.getComponentType().getName(),
                Collectors.summingInt(c -> 1)
            ));
        byComponentType.put("Whole Blood", expiredUnits.size());
        
        // Current expiry risk
        LocalDate today = LocalDate.now();
        int expiringToday = countExpiringBetween(today, today);
        int expiringWeek = countExpiringBetween(today, today.plusDays(7));
        int expiringMonth = countExpiringBetween(today, today.plusDays(30));
        
        return ExpiryStatisticsDTO.builder()
            .startDate(startDate)
            .endDate(endDate)
            .totalExpiredUnits(expiredUnits.size())
            .totalExpiredComponents(expiredComponents.size())
            .totalExpiredVolumeMl(totalVolume)
            .expiredByBloodGroup(byBloodGroup)
            .expiredByComponentType(byComponentType)
            .expiringToday(expiringToday)
            .expiringThisWeek(expiringWeek)
            .expiringThisMonth(expiringMonth)
            .build();
    }

    // Helper methods
    
    private ExpiryReportDTO buildExpiryReport(String reportType, LocalDate startDate, LocalDate endDate) {
        List<ExpiryAlertDTO> items = new ArrayList<>();
        
        // Get blood units expiring in range
        List<BloodUnit> units = bloodUnitRepository.findByExpiryDateBetweenAndStatus(
            startDate, endDate, BloodUnit.BloodUnitStatus.AVAILABLE
        );
        
        // Get components expiring in range
        List<BloodComponent> components = componentRepository.findByExpiryDateBetweenAndStatus(
            startDate, endDate, BloodComponent.ComponentStatus.AVAILABLE
        );
        
        // Build DTOs
        for (BloodUnit unit : units) {
            items.add(buildExpiryAlertDTO(unit));
        }
        
        for (BloodComponent component : components) {
            items.add(buildExpiryAlertDTO(component));
        }
        
        return buildReportFromItems(reportType, items);
    }

    private ExpiryReportDTO buildReportFromItems(String reportType, List<ExpiryAlertDTO> items) {
        // Count by blood group
        Map<String, Integer> byBloodGroup = items.stream()
            .collect(Collectors.groupingBy(
                ExpiryAlertDTO::getBloodGroup,
                Collectors.summingInt(i -> 1)
            ));
        
        // Count by component type
        Map<String, Integer> byComponentType = items.stream()
            .collect(Collectors.groupingBy(
                i -> i.getComponentType() != null ? i.getComponentType() : "Whole Blood",
                Collectors.summingInt(i -> 1)
            ));
        
        // Count by priority
        long criticalCount = items.stream().filter(i -> "CRITICAL".equals(i.getPriority())).count();
        long highCount = items.stream().filter(i -> "HIGH".equals(i.getPriority())).count();
        long mediumCount = items.stream().filter(i -> "MEDIUM".equals(i.getPriority())).count();
        long lowCount = items.stream().filter(i -> "LOW".equals(i.getPriority())).count();
        
        long bloodUnitsCount = items.stream().filter(i -> "BLOOD_UNIT".equals(i.getItemType())).count();
        long componentsCount = items.stream().filter(i -> "COMPONENT".equals(i.getItemType())).count();
        
        int totalVolume = items.stream().mapToInt(i -> i.getVolumeMl() != null ? i.getVolumeMl() : 0).sum();
        
        return ExpiryReportDTO.builder()
            .reportType(reportType)
            .reportDate(LocalDate.now())
            .totalItems(items.size())
            .bloodUnitsCount((int) bloodUnitsCount)
            .componentsCount((int) componentsCount)
            .totalVolumeMl(totalVolume)
            .items(items)
            .countByBloodGroup(byBloodGroup)
            .countByComponentType(byComponentType)
            .criticalCount((int) criticalCount)
            .highCount((int) highCount)
            .mediumCount((int) mediumCount)
            .lowCount((int) lowCount)
            .build();
    }

    private ExpiryAlertDTO buildExpiryAlertDTO(BloodUnit unit) {
        long daysUntilExpiry = ChronoUnit.DAYS.between(LocalDate.now(), unit.getExpiryDate());
        
        return ExpiryAlertDTO.builder()
            .id(unit.getBloodUnitId())
            .itemType("BLOOD_UNIT")
            .itemId(unit.getBloodUnitId())
            .barcode(unit.getBarcode())
            .bloodGroup(unit.getBloodGroup().name())
            .componentType(null)
            .expiryDate(unit.getExpiryDate())
            .daysUntilExpiry((int) daysUntilExpiry)
            .priority(calculatePriority((int) daysUntilExpiry))
            .status(unit.getStatus().name())
            .volumeMl(unit.getVolumeMl())
            .build();
    }

    private ExpiryAlertDTO buildExpiryAlertDTO(BloodComponent component) {
        long daysUntilExpiry = ChronoUnit.DAYS.between(LocalDate.now(), component.getExpiryDate());
        
        return ExpiryAlertDTO.builder()
            .id(component.getComponentId())
            .itemType("COMPONENT")
            .itemId(component.getComponentId())
            .barcode(component.getComponentCode())
            .bloodGroup(component.getBloodGroup().name())
            .componentType(component.getComponentType().getName())
            .expiryDate(component.getExpiryDate())
            .daysUntilExpiry((int) daysUntilExpiry)
            .priority(calculatePriority((int) daysUntilExpiry))
            .status(component.getStatus().name())
            .volumeMl(component.getVolumeMl())
            .build();
    }

    private FEFORecommendationDTO buildFEFORecommendation(BloodUnit unit) {
        long daysUntilExpiry = ChronoUnit.DAYS.between(LocalDate.now(), unit.getExpiryDate());
        int priorityScore = calculatePriorityScore((int) daysUntilExpiry);
        String priorityLevel = calculatePriority((int) daysUntilExpiry);
        
        String recommendation = String.format(
            "Use this unit within %d days. Priority: %s",
            daysUntilExpiry, priorityLevel
        );
        
        return FEFORecommendationDTO.builder()
            .id(unit.getBloodUnitId())
            .itemType("BLOOD_UNIT")
            .barcode(unit.getBarcode())
            .bloodGroup(unit.getBloodGroup().name())
            .rhFactor(unit.getRhFactor().name())
            .componentType(null)
            .expiryDate(unit.getExpiryDate())
            .daysUntilExpiry((int) daysUntilExpiry)
            .priorityScore(priorityScore)
            .priorityLevel(priorityLevel)
            .volumeMl(unit.getVolumeMl())
            .collectionDate(unit.getCollectionDate())
            .recommendation(recommendation)
            .build();
    }

    private FEFORecommendationDTO buildFEFORecommendation(BloodComponent component) {
        long daysUntilExpiry = ChronoUnit.DAYS.between(LocalDate.now(), component.getExpiryDate());
        int priorityScore = calculatePriorityScore((int) daysUntilExpiry);
        String priorityLevel = calculatePriority((int) daysUntilExpiry);
        
        String recommendation = String.format(
            "Use this %s within %d days. Priority: %s",
            component.getComponentType().getName(), daysUntilExpiry, priorityLevel
        );
        
        return FEFORecommendationDTO.builder()
            .id(component.getComponentId())
            .itemType("COMPONENT")
            .barcode(component.getComponentCode())
            .bloodGroup(component.getBloodGroup().name())
            .rhFactor(component.getRhFactor().name())
            .componentType(component.getComponentType().getName())
            .expiryDate(component.getExpiryDate())
            .daysUntilExpiry((int) daysUntilExpiry)
            .priorityScore(priorityScore)
            .priorityLevel(priorityLevel)
            .volumeMl(component.getVolumeMl())
            .collectionDate(component.getSeparationDate())
            .recommendation(recommendation)
            .build();
    }

    private String calculatePriority(int daysUntilExpiry) {
        if (daysUntilExpiry <= 2) return "CRITICAL";
        if (daysUntilExpiry <= 7) return "HIGH";
        if (daysUntilExpiry <= 14) return "MEDIUM";
        return "LOW";
    }

    private int calculatePriorityScore(int daysUntilExpiry) {
        if (daysUntilExpiry <= 2) return 1; // CRITICAL
        if (daysUntilExpiry <= 7) return 2; // HIGH
        if (daysUntilExpiry <= 14) return 3; // MEDIUM
        return 4; // LOW
    }

    private int generateAlertsForRange(LocalDate startDate, LocalDate endDate, String alertType, String severity) {
        int count = 0;
        
        // Convert string to enum
        StockAlert.AlertType alertTypeEnum = StockAlert.AlertType.valueOf(alertType);
        StockAlert.Severity severityEnum = StockAlert.Severity.valueOf(severity);
        
        // Check blood units
        List<BloodUnit> units = bloodUnitRepository.findByExpiryDateBetweenAndStatus(
            startDate, endDate, BloodUnit.BloodUnitStatus.AVAILABLE
        );
        
        for (BloodUnit unit : units) {
            // Check if alert already exists
            boolean exists = alertRepository.existsByAlertTypeAndBloodGroupAndComponentTypeIsNull(
                alertTypeEnum, unit.getBloodGroup()
            );
            
            if (!exists) {
                StockAlert alert = new StockAlert();
                alert.setAlertType(alertTypeEnum);
                alert.setBloodGroup(unit.getBloodGroup());
                alert.setAlertMessage(String.format(
                    "%s: Whole Blood %s expiring on %s",
                    severity, unit.getBloodGroup(), unit.getExpiryDate()
                ));
                alert.setSeverity(severityEnum);
                alert.setIsAcknowledged(false);
                alert.setCreatedAt(LocalDateTime.now());
                alertRepository.save(alert);
                count++;
            }
        }
        
        // Check components
        List<BloodComponent> components = componentRepository.findByExpiryDateBetweenAndStatus(
            startDate, endDate, BloodComponent.ComponentStatus.AVAILABLE
        );
        
        for (BloodComponent component : components) {
            boolean exists = alertRepository.existsByAlertTypeAndBloodGroupAndComponentType_ComponentTypeId(
                alertTypeEnum, component.getBloodGroup(), component.getComponentType().getComponentTypeId()
            );
            
            if (!exists) {
                StockAlert alert = new StockAlert();
                alert.setAlertType(alertTypeEnum);
                alert.setBloodGroup(component.getBloodGroup());
                alert.setComponentType(component.getComponentType());
                alert.setAlertMessage(String.format(
                    "%s: %s %s expiring on %s",
                    severity, component.getComponentType().getName(), 
                    component.getBloodGroup(), component.getExpiryDate()
                ));
                alert.setSeverity(severityEnum);
                alert.setIsAcknowledged(false);
                alert.setCreatedAt(LocalDateTime.now());
                alertRepository.save(alert);
                count++;
            }
        }
        
        return count;
    }

    private int countExpiringBetween(LocalDate startDate, LocalDate endDate) {
        int count = bloodUnitRepository.countByExpiryDateBetweenAndStatus(
            startDate, endDate, BloodUnit.BloodUnitStatus.AVAILABLE
        );
        count += componentRepository.countByExpiryDateBetweenAndStatus(
            startDate, endDate, BloodComponent.ComponentStatus.AVAILABLE
        );
        return count;
    }
}
