package org.backend.bbms.services.bloodbank;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.bloodbank.*;
import org.backend.bbms.entity.BloodUnit;
import org.backend.bbms.entity.Donor;
import org.backend.bbms.repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportsServiceImpl implements ReportsService {

    private final BloodUnitRepository bloodUnitRepository;
    private final BloodComponentRepository bloodComponentRepository;
    private final WastageRecordRepository wastageRecordRepository;
    private final BloodTransferRepository bloodTransferRepository;
    private final StockThresholdRepository stockThresholdRepository;

    @Override
    @Transactional(readOnly = true)
    public DailyCollectionReportDTO getDailyCollectionReport(LocalDate reportDate) {
        log.info("Generating daily collection report for {}", reportDate);

        DailyCollectionReportDTO report = new DailyCollectionReportDTO();
        report.setReportDate(reportDate);

        // Get all units collected on this date
        List<BloodUnit> collectedUnits = bloodUnitRepository.findByCollectionDate(reportDate);

        report.setTotalUnitsCollected((long) collectedUnits.size());
        report.setTotalVolumeMl(collectedUnits.stream()
                .mapToInt(BloodUnit::getVolumeMl)
                .sum());

        // Group by blood group
        Map<String, Long> byBloodGroup = collectedUnits.stream()
                .collect(Collectors.groupingBy(
                        unit -> unit.getBloodGroup().name(),
                        Collectors.counting()
                ));
        report.setCollectionsByBloodGroup(byBloodGroup);

        // Calculate average volume
        if (!collectedUnits.isEmpty()) {
            report.setAverageVolumePerUnit(
                    (double) report.getTotalVolumeMl() / collectedUnits.size()
            );
        } else {
            report.setAverageVolumePerUnit(0.0);
        }

        // Donor statistics (simplified - would need donor repository for full implementation)
        report.setActualDonations((long) collectedUnits.size());
        report.setEligibleDonors(0L); // Would need donor repository

        // Collections by donor type (placeholder)
        Map<String, Long> byDonorType = new HashMap<>();
        byDonorType.put("VOLUNTARY", (long) collectedUnits.size());
        report.setCollectionsByDonorType(byDonorType);

        return report;
    }

    @Override
    @Transactional(readOnly = true)
    public DailyIssueReportDTO getDailyIssueReport(LocalDate reportDate) {
        log.info("Generating daily issue report for {}", reportDate);

        DailyIssueReportDTO report = new DailyIssueReportDTO();
        report.setReportDate(reportDate);

        // Get units issued on this date (status changed to ISSUED)
        List<BloodUnit> issuedUnits = bloodUnitRepository.findByStatus(BloodUnit.BloodUnitStatus.ISSUED);
        // Filter by date (would need history table for accurate date filtering)
        
        report.setTotalUnitsIssued((long) issuedUnits.size());
        report.setTotalComponentsIssued(0L); // Would need component history

        report.setTotalVolumeMl(issuedUnits.stream()
                .mapToInt(BloodUnit::getVolumeMl)
                .sum());

        // Group by blood group
        Map<String, Long> byBloodGroup = issuedUnits.stream()
                .collect(Collectors.groupingBy(
                        unit -> unit.getBloodGroup().name(),
                        Collectors.counting()
                ));
        report.setIssuesByBloodGroup(byBloodGroup);

        // Issues by component type (placeholder)
        Map<String, Long> byComponentType = new HashMap<>();
        report.setIssuesByComponentType(byComponentType);

        // Emergency vs scheduled (placeholder)
        report.setEmergencyIssues(0L);
        report.setScheduledIssues((long) issuedUnits.size());

        return report;
    }

    @Override
    @Transactional(readOnly = true)
    public StockSummaryReportDTO getStockSummaryReport() {
        log.info("Generating stock summary report");

        StockSummaryReportDTO report = new StockSummaryReportDTO();
        report.setReportDate(LocalDate.now());

        // Total counts
        report.setTotalBloodUnits(bloodUnitRepository.count());
        report.setTotalComponents(bloodComponentRepository.count());

        // By status
        report.setAvailableUnits(bloodUnitRepository.countByStatus(BloodUnit.BloodUnitStatus.AVAILABLE));
        report.setReservedUnits(bloodUnitRepository.countByStatus(BloodUnit.BloodUnitStatus.RESERVED));
        report.setIssuedUnits(bloodUnitRepository.countByStatus(BloodUnit.BloodUnitStatus.ISSUED));

        // Stock by blood group
        Map<String, Long> stockByBloodGroup = new HashMap<>();
        for (Donor.BloodGroup bloodGroup : Donor.BloodGroup.values()) {
            Long count = bloodUnitRepository.countAvailableByBloodGroup(bloodGroup);
            stockByBloodGroup.put(bloodGroup.name(), count);
        }
        report.setStockByBloodGroup(stockByBloodGroup);

        // Stock by component type (placeholder)
        Map<String, Long> stockByComponentType = new HashMap<>();
        report.setStockByComponentType(stockByComponentType);

        // Low stock items
        List<LowStockItemDTO> lowStockItems = getLowStockItems();
        report.setLowStockItems(lowStockItems);

        // Expiring items
        List<ExpiringItemDTO> expiringItems = getExpiringItems(7);
        report.setExpiringItems(expiringItems);

        return report;
    }

    @Override
    @Transactional(readOnly = true)
    public UtilizationReportDTO getUtilizationReport(LocalDate startDate, LocalDate endDate) {
        log.info("Generating utilization report from {} to {}", startDate, endDate);

        UtilizationReportDTO report = new UtilizationReportDTO();
        report.setStartDate(startDate);
        report.setEndDate(endDate);

        // Collections in date range
        List<BloodUnit> collectedUnits = bloodUnitRepository.findByCollectionDateBetween(startDate, endDate);
        report.setTotalCollected((long) collectedUnits.size());

        // Issued units
        List<BloodUnit> issuedUnits = bloodUnitRepository.findByStatus(BloodUnit.BloodUnitStatus.ISSUED);
        report.setTotalIssued((long) issuedUnits.size());

        // Wasted units
        Long wastedCount = wastageRecordRepository.countByWastageDateBetween(startDate, endDate);
        report.setTotalWasted(wastedCount);

        // Transfers
        Long transferredOut = bloodTransferRepository.countByTransferType(
                org.backend.bbms.entity.BloodTransfer.TransferType.OUTGOING
        );
        Long transferredIn = bloodTransferRepository.countByTransferType(
                org.backend.bbms.entity.BloodTransfer.TransferType.INCOMING
        );
        report.setTotalTransferredOut(transferredOut);
        report.setTotalTransferredIn(transferredIn);

        // Calculate rates
        if (report.getTotalCollected() > 0) {
            report.setUtilizationRate(
                    (report.getTotalIssued().doubleValue() / report.getTotalCollected()) * 100
            );
            report.setWastageRate(
                    (report.getTotalWasted().doubleValue() / report.getTotalCollected()) * 100
            );
        } else {
            report.setUtilizationRate(0.0);
            report.setWastageRate(0.0);
        }

        // Current stock
        report.setCurrentStock(bloodUnitRepository.countByStatus(BloodUnit.BloodUnitStatus.AVAILABLE));

        // Expired units
        report.setExpiredUnits(bloodUnitRepository.countByStatus(BloodUnit.BloodUnitStatus.EXPIRED));

        return report;
    }

    @Override
    @Transactional(readOnly = true)
    public TrendAnalysisDTO getTrendAnalysis(LocalDate startDate, LocalDate endDate, String period) {
        log.info("Generating trend analysis from {} to {} with period {}", startDate, endDate, period);

        TrendAnalysisDTO analysis = new TrendAnalysisDTO();
        analysis.setPeriod(period);

        // Collection trend
        List<TrendDataPointDTO> collectionTrend = generateCollectionTrend(startDate, endDate, period);
        analysis.setCollectionTrend(collectionTrend);

        // Issue trend (simplified)
        List<TrendDataPointDTO> issueTrend = new ArrayList<>();
        analysis.setIssueTrend(issueTrend);

        // Wastage trend
        List<TrendDataPointDTO> wastageTrend = generateWastageTrend(startDate, endDate, period);
        analysis.setWastageTrend(wastageTrend);

        // Stock trend (simplified)
        List<TrendDataPointDTO> stockTrend = new ArrayList<>();
        analysis.setStockTrend(stockTrend);

        return analysis;
    }

    // Helper methods
    private List<LowStockItemDTO> getLowStockItems() {
        List<LowStockItemDTO> lowStockItems = new ArrayList<>();

        // Get all thresholds and check against current stock
        // This is a simplified version
        for (Donor.BloodGroup bloodGroup : Donor.BloodGroup.values()) {
            Long currentStock = bloodUnitRepository.countAvailableByBloodGroup(bloodGroup);
            
            // Simplified threshold check (would use actual thresholds from database)
            if (currentStock < 20) {
                LowStockItemDTO item = new LowStockItemDTO();
                item.setBloodGroup(bloodGroup.name());
                item.setCurrentStock(currentStock);
                item.setMinimumLevel(20L);
                item.setCriticalLevel(10L);
                item.setSeverity(currentStock < 10 ? "CRITICAL" : "WARNING");
                lowStockItems.add(item);
            }
        }

        return lowStockItems;
    }

    private List<ExpiringItemDTO> getExpiringItems(int days) {
        List<ExpiringItemDTO> expiringItems = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalDate futureDate = today.plusDays(days);

        // Get expiring blood units
        List<BloodUnit> expiringUnits = bloodUnitRepository.findByExpiryDateBetween(today, futureDate);
        
        for (BloodUnit unit : expiringUnits) {
            ExpiringItemDTO item = new ExpiringItemDTO();
            item.setItemType("BLOOD_UNIT");
            item.setItemId(unit.getBloodUnitId());
            item.setCode(unit.getBarcode());
            item.setBloodGroup(unit.getBloodGroup().name());
            item.setExpiryDate(unit.getExpiryDate());
            
            long daysUntil = ChronoUnit.DAYS.between(today, unit.getExpiryDate());
            item.setDaysUntilExpiry((int) daysUntil);
            
            if (daysUntil <= 2) {
                item.setSeverity("CRITICAL");
            } else if (daysUntil <= 7) {
                item.setSeverity("WARNING");
            } else {
                item.setSeverity("NOTICE");
            }
            
            expiringItems.add(item);
        }

        return expiringItems;
    }

    private List<TrendDataPointDTO> generateCollectionTrend(LocalDate startDate, LocalDate endDate, String period) {
        List<TrendDataPointDTO> trend = new ArrayList<>();

        if ("DAILY".equalsIgnoreCase(period)) {
            LocalDate current = startDate;
            while (!current.isAfter(endDate)) {
                List<BloodUnit> units = bloodUnitRepository.findByCollectionDate(current);
                TrendDataPointDTO point = new TrendDataPointDTO();
                point.setLabel(current.toString());
                point.setValue((long) units.size());
                trend.add(point);
                current = current.plusDays(1);
            }
        } else if ("MONTHLY".equalsIgnoreCase(period)) {
            // Simplified monthly aggregation
            List<BloodUnit> units = bloodUnitRepository.findByCollectionDateBetween(startDate, endDate);
            TrendDataPointDTO point = new TrendDataPointDTO();
            point.setLabel(startDate.getMonth().toString());
            point.setValue((long) units.size());
            trend.add(point);
        }

        return trend;
    }

    private List<TrendDataPointDTO> generateWastageTrend(LocalDate startDate, LocalDate endDate, String period) {
        List<TrendDataPointDTO> trend = new ArrayList<>();

        if ("MONTHLY".equalsIgnoreCase(period)) {
            Long count = wastageRecordRepository.countByWastageDateBetween(startDate, endDate);
            TrendDataPointDTO point = new TrendDataPointDTO();
            point.setLabel(startDate.getMonth().toString());
            point.setValue(count);
            trend.add(point);
        }

        return trend;
    }
}
