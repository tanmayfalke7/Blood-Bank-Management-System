package org.backend.bbms.controllers.bloodbank;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.ApiResponse;
import org.backend.bbms.DTO.bloodbank.*;
import org.backend.bbms.services.bloodbank.ReportsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/bloodbank/reports")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK')")
public class ReportsController {

    private final ReportsService reportsService;

    /**
     * Get daily collection report
     */
    @GetMapping("/daily-collection")
    public ResponseEntity<ApiResponse<DailyCollectionReportDTO>> getDailyCollectionReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate reportDate) {
        log.info("Fetching daily collection report for {}", reportDate);
        
        LocalDate date = reportDate != null ? reportDate : LocalDate.now();
        DailyCollectionReportDTO report = reportsService.getDailyCollectionReport(date);
        
        return ResponseEntity.ok(ApiResponse.success("Daily collection report retrieved successfully", report));
    }

    /**
     * Get daily issue report
     */
    @GetMapping("/daily-issue")
    public ResponseEntity<ApiResponse<DailyIssueReportDTO>> getDailyIssueReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate reportDate) {
        log.info("Fetching daily issue report for {}", reportDate);
        
        LocalDate date = reportDate != null ? reportDate : LocalDate.now();
        DailyIssueReportDTO report = reportsService.getDailyIssueReport(date);
        
        return ResponseEntity.ok(ApiResponse.success("Daily issue report retrieved successfully", report));
    }

    /**
     * Get stock summary report
     */
    @GetMapping("/stock-summary")
    public ResponseEntity<ApiResponse<StockSummaryReportDTO>> getStockSummaryReport() {
        log.info("Fetching stock summary report");
        
        StockSummaryReportDTO report = reportsService.getStockSummaryReport();
        return ResponseEntity.ok(ApiResponse.success("Stock summary report retrieved successfully", report));
    }

    /**
     * Get utilization report
     */
    @GetMapping("/utilization")
    public ResponseEntity<ApiResponse<UtilizationReportDTO>> getUtilizationReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("Fetching utilization report from {} to {}", startDate, endDate);
        
        UtilizationReportDTO report = reportsService.getUtilizationReport(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Utilization report retrieved successfully", report));
    }

    /**
     * Get trend analysis
     */
    @GetMapping("/trends")
    public ResponseEntity<ApiResponse<TrendAnalysisDTO>> getTrendAnalysis(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "MONTHLY") String period) {
        log.info("Fetching trend analysis from {} to {} with period {}", startDate, endDate, period);
        
        TrendAnalysisDTO analysis = reportsService.getTrendAnalysis(startDate, endDate, period);
        return ResponseEntity.ok(ApiResponse.success("Trend analysis retrieved successfully", analysis));
    }

    /**
     * Get wastage report (delegates to wastage management)
     */
    @GetMapping("/wastage")
    public ResponseEntity<ApiResponse<String>> getWastageReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("Wastage report endpoint - redirecting to /api/bloodbank/wastage/analytics");
        
        return ResponseEntity.ok(ApiResponse.success(
                "Please use /api/bloodbank/wastage/analytics endpoint for wastage reports",
                "Redirect to wastage analytics"
        ));
    }
}
