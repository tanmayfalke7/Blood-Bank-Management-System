package org.backend.bbms.controllers.bloodbank;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.ApiResponse;
import org.backend.bbms.DTO.bloodbank.*;
import org.backend.bbms.entity.User;
import org.backend.bbms.services.bloodbank.WastageManagementService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/bloodbank/wastage")
@RequiredArgsConstructor
@Slf4j
public class WastageManagementController {

    private final WastageManagementService wastageManagementService;

    /**
     * Record new wastage
     * POST /api/bloodbank/wastage
     */
    @PostMapping
    public ResponseEntity<ApiResponse<WastageRecordDTO>> recordWastage(
            @RequestBody WastageRecordCreateDTO dto,
            HttpServletRequest request) {
        log.info("Recording wastage: {}", dto);
        
        User currentUser = (User) request.getAttribute("user");
        Long userId = currentUser.getUserId();
        
        WastageRecordDTO wastage = wastageManagementService.recordWastage(dto, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Wastage recorded successfully", wastage));
    }

    /**
     * Get wastage records with pagination and filters
     * GET /api/bloodbank/wastage
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<WastageRecordDTO>>> getWastageRecords(
            @RequestParam(required = false) String reason,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "wastageDate") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        
        log.info("Fetching wastage records - reason: {}, startDate: {}, endDate: {}", reason, startDate, endDate);
        
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<WastageRecordDTO> wastageRecords = wastageManagementService.getWastageRecords(
                reason, startDate, endDate, pageable);
        
        return ResponseEntity.ok(ApiResponse.success("Wastage records retrieved successfully", wastageRecords));
    }

    /**
     * Get wastage record by ID
     * GET /api/bloodbank/wastage/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WastageRecordDTO>> getWastageById(@PathVariable Long id) {
        log.info("Fetching wastage record with ID: {}", id);
        
        WastageRecordDTO wastage = wastageManagementService.getWastageById(id);
        return ResponseEntity.ok(ApiResponse.success("Wastage record retrieved successfully", wastage));
    }

    /**
     * Update wastage record
     * PUT /api/bloodbank/wastage/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<WastageRecordDTO>> updateWastage(
            @PathVariable Long id,
            @RequestBody WastageRecordCreateDTO dto) {
        log.info("Updating wastage record with ID: {}", id);
        
        WastageRecordDTO updated = wastageManagementService.updateWastage(id, dto);
        return ResponseEntity.ok(ApiResponse.success("Wastage record updated successfully", updated));
    }

    /**
     * Get wastage analytics dashboard
     * GET /api/bloodbank/wastage/analytics
     */
    @GetMapping("/analytics")
    public ResponseEntity<ApiResponse<WastageAnalyticsDTO>> getWastageAnalytics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        log.info("Fetching wastage analytics from {} to {}", startDate, endDate);
        
        WastageAnalyticsDTO analytics = wastageManagementService.getWastageAnalytics(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Wastage analytics retrieved successfully", analytics));
    }

    /**
     * Get wastage grouped by reason
     * GET /api/bloodbank/wastage/by-reason
     */
    @GetMapping("/by-reason")
    public ResponseEntity<ApiResponse<List<WastageByReasonDTO>>> getWastageByReason(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        log.info("Fetching wastage by reason from {} to {}", startDate, endDate);
        
        List<WastageByReasonDTO> wastageByReason = wastageManagementService.getWastageByReason(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Wastage by reason retrieved successfully", wastageByReason));
    }

    /**
     * Get wastage grouped by blood group
     * GET /api/bloodbank/wastage/by-blood-group
     */
    @GetMapping("/by-blood-group")
    public ResponseEntity<ApiResponse<List<WastageByBloodGroupDTO>>> getWastageByBloodGroup(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        log.info("Fetching wastage by blood group from {} to {}", startDate, endDate);
        
        List<WastageByBloodGroupDTO> wastageByBloodGroup = wastageManagementService.getWastageByBloodGroup(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Wastage by blood group retrieved successfully", wastageByBloodGroup));
    }

    /**
     * Get wastage grouped by component type
     * GET /api/bloodbank/wastage/by-component
     */
    @GetMapping("/by-component")
    public ResponseEntity<ApiResponse<List<WastageByComponentDTO>>> getWastageByComponentType(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        log.info("Fetching wastage by component type from {} to {}", startDate, endDate);
        
        List<WastageByComponentDTO> wastageByComponent = wastageManagementService.getWastageByComponentType(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Wastage by component type retrieved successfully", wastageByComponent));
    }

    /**
     * Get wastage trends over time
     * GET /api/bloodbank/wastage/trends
     */
    @GetMapping("/trends")
    public ResponseEntity<ApiResponse<List<WastageTrendDTO>>> getWastageTrends(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        log.info("Fetching wastage trends from {} to {}", startDate, endDate);
        
        List<WastageTrendDTO> trends = wastageManagementService.getWastageTrends(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Wastage trends retrieved successfully", trends));
    }

    /**
     * Get total wastage cost
     * GET /api/bloodbank/wastage/total-cost
     */
    @GetMapping("/total-cost")
    public ResponseEntity<ApiResponse<BigDecimal>> getTotalWastageCost(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        log.info("Calculating total wastage cost from {} to {}", startDate, endDate);
        
        BigDecimal totalCost = wastageManagementService.getTotalWastageCost(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Total wastage cost calculated successfully", totalCost));
    }
}
