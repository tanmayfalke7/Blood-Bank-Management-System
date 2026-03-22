package org.backend.bbms.controllers.bloodbank;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.ApiResponse;
import org.backend.bbms.DTO.bloodbank.ExpiryReportDTO;
import org.backend.bbms.DTO.bloodbank.ExpiryStatisticsDTO;
import org.backend.bbms.DTO.bloodbank.FEFORecommendationDTO;
import org.backend.bbms.entity.Donor;
import org.backend.bbms.services.bloodbank.ExpiryManagementService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/bloodbank/expiry")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
public class ExpiryManagementController {

    private final ExpiryManagementService expiryService;

    @GetMapping("/today")
    public ApiResponse<ExpiryReportDTO> getUnitsExpiringToday() {
        log.info("REST request to get units expiring today");
        ExpiryReportDTO report = expiryService.getUnitsExpiringToday();
        return ApiResponse.success("Units expiring today retrieved successfully", report);
    }

    @GetMapping("/days/{days}")
    public ApiResponse<ExpiryReportDTO> getUnitsExpiringInDays(@PathVariable int days) {
        log.info("REST request to get units expiring in {} days", days);
        ExpiryReportDTO report = expiryService.getUnitsExpiringInDays(days);
        return ApiResponse.success(
            String.format("Units expiring in %d days retrieved successfully", days), 
            report
        );
    }

    @GetMapping("/week")
    public ApiResponse<ExpiryReportDTO> getUnitsExpiringThisWeek() {
        log.info("REST request to get units expiring this week");
        ExpiryReportDTO report = expiryService.getUnitsExpiringThisWeek();
        return ApiResponse.success("Units expiring this week retrieved successfully", report);
    }

    @GetMapping("/month")
    public ApiResponse<ExpiryReportDTO> getUnitsExpiringThisMonth() {
        log.info("REST request to get units expiring this month");
        ExpiryReportDTO report = expiryService.getUnitsExpiringThisMonth();
        return ApiResponse.success("Units expiring this month retrieved successfully", report);
    }

    @GetMapping("/expired")
    public ApiResponse<ExpiryReportDTO> getExpiredUnits() {
        log.info("REST request to get expired units");
        ExpiryReportDTO report = expiryService.getExpiredUnits();
        return ApiResponse.success("Expired units retrieved successfully", report);
    }

    @PostMapping("/process")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'BLOOD_BANK')")
    public ApiResponse<Void> processExpiredUnits() {
        log.info("REST request to manually process expired units");
        expiryService.processExpiredUnits();
        return ApiResponse.success("Expired units processed successfully", null);
    }

    @GetMapping("/fefo")
    public ApiResponse<List<FEFORecommendationDTO>> getFEFORecommendations(
            @RequestParam Donor.BloodGroup bloodGroup,
            @RequestParam(required = false) Long componentTypeId,
            @RequestParam(defaultValue = "10") int limit) {
        log.info("REST request to get FEFO recommendations for {} {}", 
                 bloodGroup, componentTypeId != null ? "component type " + componentTypeId : "whole blood");
        List<FEFORecommendationDTO> recommendations = expiryService.getFEFORecommendations(
            bloodGroup, componentTypeId, limit
        );
        return ApiResponse.success("FEFO recommendations retrieved successfully", recommendations);
    }

    @GetMapping("/statistics")
    public ApiResponse<ExpiryStatisticsDTO> getExpiryStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("REST request to get expiry statistics from {} to {}", startDate, endDate);
        ExpiryStatisticsDTO statistics = expiryService.getExpiryStatistics(startDate, endDate);
        return ApiResponse.success("Expiry statistics retrieved successfully", statistics);
    }

    @PostMapping("/generate-alerts")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'BLOOD_BANK')")
    public ApiResponse<Void> generateExpiryAlerts() {
        log.info("REST request to manually generate expiry alerts");
        expiryService.generateExpiryAlerts();
        return ApiResponse.success("Expiry alerts generated successfully", null);
    }
}
