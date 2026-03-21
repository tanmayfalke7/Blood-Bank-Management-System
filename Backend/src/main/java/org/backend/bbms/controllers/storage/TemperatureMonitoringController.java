package org.backend.bbms.controllers.storage;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.ApiResponse;
import org.backend.bbms.DTO.storage.TemperatureLogCreateDTO;
import org.backend.bbms.DTO.storage.TemperatureLogDTO;
import org.backend.bbms.services.storage.TemperatureMonitoringService;
import org.backend.bbms.Utils.JwtUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/bloodbank/storage")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class TemperatureMonitoringController {

    private final TemperatureMonitoringService temperatureMonitoringService;
    private final JwtUtil jwtUtil;

    @PostMapping("/{locationId}/temperature")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK')")
    public ResponseEntity<ApiResponse<TemperatureLogDTO>> recordTemperature(
            @PathVariable Long locationId,
            @Valid @RequestBody TemperatureLogCreateDTO dto,
            @RequestHeader("Authorization") String token) {
        log.info("REST request to record temperature for location: {}", locationId);
        
        // Extract username from token
        String jwt = token.substring(7); // Remove "Bearer " prefix
        String username = jwtUtil.extractUsername(jwt);
        
        // Get user ID from username (will be handled in service layer)
        dto.setStorageLocationId(locationId);
        
        // For now, we'll pass a default user ID of 17 (admin user)
        // In production, you should fetch the user from UserRepository by username
        Long userId = 17L; // TODO: Get from UserRepository
        
        TemperatureLogDTO recorded = temperatureMonitoringService.recordTemperature(dto, userId);
        
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Temperature recorded successfully", recorded));
    }

    @GetMapping("/{locationId}/temperature")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<Page<TemperatureLogDTO>>> getTemperatureLogsForLocation(
            @PathVariable Long locationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("REST request to get temperature logs for location: {}", locationId);
        
        Sort sort = Sort.by("recordedAt").descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<TemperatureLogDTO> logs = temperatureMonitoringService.getTemperatureLogsForLocation(locationId, pageable);
        return ResponseEntity.ok(ApiResponse.success("Temperature logs retrieved successfully", logs));
    }

    @GetMapping("/temperature/deviations")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK')")
    public ResponseEntity<ApiResponse<List<TemperatureLogDTO>>> getTemperatureDeviations(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("REST request to get temperature deviations from {} to {}", startDate, endDate);
        
        List<TemperatureLogDTO> deviations = temperatureMonitoringService.getTemperatureDeviations(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Temperature deviations retrieved successfully", deviations));
    }

    @GetMapping("/temperature/recent")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<List<TemperatureLogDTO>>> getRecentTemperatureLogs(
            @RequestParam(defaultValue = "50") int limit) {
        log.info("REST request to get recent temperature logs, limit: {}", limit);
        
        List<TemperatureLogDTO> logs = temperatureMonitoringService.getRecentTemperatureLogs(limit);
        return ResponseEntity.ok(ApiResponse.success("Recent temperature logs retrieved successfully", logs));
    }

    @GetMapping("/temperature/deviations/today")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK')")
    public ResponseEntity<ApiResponse<List<TemperatureLogDTO>>> getDeviationsToday() {
        log.info("REST request to get temperature deviations for today");
        
        List<TemperatureLogDTO> deviations = temperatureMonitoringService.getDeviationsToday();
        return ResponseEntity.ok(ApiResponse.success("Today's temperature deviations retrieved successfully", deviations));
    }

    @GetMapping("/temperature/deviations/week")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK')")
    public ResponseEntity<ApiResponse<List<TemperatureLogDTO>>> getDeviationsThisWeek() {
        log.info("REST request to get temperature deviations for this week");
        
        List<TemperatureLogDTO> deviations = temperatureMonitoringService.getDeviationsThisWeek();
        return ResponseEntity.ok(ApiResponse.success("This week's temperature deviations retrieved successfully", deviations));
    }

    @GetMapping("/{locationId}/temperature/latest")
    @PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
    public ResponseEntity<ApiResponse<List<TemperatureLogDTO>>> getLatestLogsForLocation(
            @PathVariable Long locationId,
            @RequestParam(defaultValue = "10") int limit) {
        log.info("REST request to get latest {} temperature logs for location: {}", limit, locationId);
        
        List<TemperatureLogDTO> logs = temperatureMonitoringService.getLatestLogsForLocation(locationId, limit);
        return ResponseEntity.ok(ApiResponse.success("Latest temperature logs retrieved successfully", logs));
    }
}
