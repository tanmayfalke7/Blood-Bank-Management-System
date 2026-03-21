package org.backend.bbms.services.bloodbank;

import org.backend.bbms.DTO.bloodbank.*;

import java.time.LocalDate;

public interface ReportsService {

    // Daily reports
    DailyCollectionReportDTO getDailyCollectionReport(LocalDate reportDate);
    DailyIssueReportDTO getDailyIssueReport(LocalDate reportDate);

    // Stock reports
    StockSummaryReportDTO getStockSummaryReport();

    // Utilization report
    UtilizationReportDTO getUtilizationReport(LocalDate startDate, LocalDate endDate);

    // Trend analysis
    TrendAnalysisDTO getTrendAnalysis(LocalDate startDate, LocalDate endDate, String period);
}
