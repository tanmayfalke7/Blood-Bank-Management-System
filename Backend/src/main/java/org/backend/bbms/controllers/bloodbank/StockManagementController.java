package org.backend.bbms.controllers.bloodbank;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.ApiResponse;
import org.backend.bbms.DTO.bloodbank.*;
import org.backend.bbms.entity.User;
import org.backend.bbms.services.bloodbank.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/bloodbank/stock")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
public class StockManagementController {

    private final StockManagementService stockService;
    private final StockThresholdService thresholdService;
    private final StockAlertService alertService;

    @GetMapping("/dashboard")
    public ApiResponse<StockDashboardDTO> getStockDashboard() {
        log.info("REST request to get stock dashboard");
        StockDashboardDTO dashboard = stockService.getStockDashboard();
        return ApiResponse.success("Stock dashboard retrieved successfully", dashboard);
    }

    @GetMapping("/summary")
    public ApiResponse<List<StockSummaryDTO>> getStockSummary() {
        log.info("REST request to get stock summary");
        List<StockSummaryDTO> summary = stockService.getStockSummary();
        return ApiResponse.success("Stock summary retrieved successfully", summary);
    }

    @PostMapping("/movements")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'BLOOD_BANK')")
    public ApiResponse<StockMovementDTO> recordStockMovement(
            @Valid @RequestBody StockMovementDTO dto,
            HttpServletRequest request) {
        log.info("REST request to record stock movement");
        User currentUser = (User) request.getAttribute("user");
        StockMovementDTO movement = stockService.recordStockMovement(dto, currentUser);
        return ApiResponse.success("Stock movement recorded successfully", movement);
    }

    @GetMapping("/movements")
    public ApiResponse<List<StockMovementDTO>> getStockMovements(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("REST request to get stock movements from {} to {}", startDate, endDate);
        List<StockMovementDTO> movements = stockService.getStockMovements(startDate, endDate);
        return ApiResponse.success("Stock movements retrieved successfully", movements);
    }

    @PostMapping("/check-alerts")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'BLOOD_BANK')")
    public ApiResponse<Void> checkAndGenerateAlerts() {
        log.info("REST request to check and generate alerts");
        stockService.checkAndGenerateAlerts();
        return ApiResponse.success("Alerts checked and generated successfully", null);
    }

    // Threshold endpoints
    @PostMapping("/thresholds")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'BLOOD_BANK')")
    public ApiResponse<StockThresholdDTO> createThreshold(@Valid @RequestBody StockThresholdDTO dto) {
        log.info("REST request to create stock threshold");
        StockThresholdDTO threshold = thresholdService.createThreshold(dto);
        return ApiResponse.success("Stock threshold created successfully", threshold);
    }

    @GetMapping("/thresholds")
    public ApiResponse<List<StockThresholdDTO>> getAllThresholds() {
        log.info("REST request to get all thresholds");
        List<StockThresholdDTO> thresholds = thresholdService.getAllThresholds();
        return ApiResponse.success("Thresholds retrieved successfully", thresholds);
    }

    @GetMapping("/thresholds/whole-blood")
    public ApiResponse<List<StockThresholdDTO>> getWholeBloodThresholds() {
        log.info("REST request to get whole blood thresholds");
        List<StockThresholdDTO> thresholds = thresholdService.getWholeBloodThresholds();
        return ApiResponse.success("Whole blood thresholds retrieved successfully", thresholds);
    }

    @GetMapping("/thresholds/component/{componentTypeId}")
    public ApiResponse<List<StockThresholdDTO>> getComponentThresholds(@PathVariable Long componentTypeId) {
        log.info("REST request to get component thresholds for type: {}", componentTypeId);
        List<StockThresholdDTO> thresholds = thresholdService.getComponentThresholds(componentTypeId);
        return ApiResponse.success("Component thresholds retrieved successfully", thresholds);
    }

    @PutMapping("/thresholds/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'BLOOD_BANK')")
    public ApiResponse<StockThresholdDTO> updateThreshold(
            @PathVariable Long id,
            @Valid @RequestBody StockThresholdDTO dto) {
        log.info("REST request to update threshold ID: {}", id);
        StockThresholdDTO threshold = thresholdService.updateThreshold(id, dto);
        return ApiResponse.success("Threshold updated successfully", threshold);
    }

    @DeleteMapping("/thresholds/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'BLOOD_BANK')")
    public ApiResponse<Void> deleteThreshold(@PathVariable Long id) {
        log.info("REST request to delete threshold ID: {}", id);
        thresholdService.deleteThreshold(id);
        return ApiResponse.success("Threshold deleted successfully", null);
    }

    // Alert endpoints
    @GetMapping("/alerts")
    public ApiResponse<List<StockAlertDTO>> getAllAlerts() {
        log.info("REST request to get all alerts");
        List<StockAlertDTO> alerts = alertService.getAllAlerts();
        return ApiResponse.success("Alerts retrieved successfully", alerts);
    }

    @GetMapping("/alerts/unacknowledged")
    public ApiResponse<List<StockAlertDTO>> getUnacknowledgedAlerts() {
        log.info("REST request to get unacknowledged alerts");
        List<StockAlertDTO> alerts = alertService.getUnacknowledgedAlerts();
        return ApiResponse.success("Unacknowledged alerts retrieved successfully", alerts);
    }

    @PutMapping("/alerts/{id}/acknowledge")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'BLOOD_BANK')")
    public ApiResponse<StockAlertDTO> acknowledgeAlert(
            @PathVariable Long id,
            HttpServletRequest request) {
        log.info("REST request to acknowledge alert ID: {}", id);
        User currentUser = (User) request.getAttribute("user");
        StockAlertDTO alert = alertService.acknowledgeAlert(id, currentUser);
        return ApiResponse.success("Alert acknowledged successfully", alert);
    }

    @DeleteMapping("/alerts/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'BLOOD_BANK')")
    public ApiResponse<Void> deleteAlert(@PathVariable Long id) {
        log.info("REST request to delete alert ID: {}", id);
        alertService.deleteAlert(id);
        return ApiResponse.success("Alert deleted successfully", null);
    }
}
