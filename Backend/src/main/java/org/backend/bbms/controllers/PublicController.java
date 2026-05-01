package org.backend.bbms.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.ApiResponse;
import org.backend.bbms.DTO.admin.DashboardStatsDTO;
import org.backend.bbms.DTO.bloodbank.StockSummaryDTO;
import org.backend.bbms.services.admin.AdminService;
import org.backend.bbms.services.bloodbank.StockManagementService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
@Slf4j
public class PublicController {

    private final AdminService adminService;
    private final StockManagementService stockManagementService;

    @GetMapping("/health")
    public ApiResponse<Map<String, String>> health() {
        return ApiResponse.success("Service is healthy", Map.of("status", "UP"));
    }

    @GetMapping("/home-stats")
    public ApiResponse<Map<String, Object>> getHomeStats() {
        log.info("Fetching public home stats");
        
        // 1. Get dashboard statistics
        DashboardStatsDTO stats = adminService.getDashboardStats();
        
        // 2. Get live whole-blood availability and aggregate by blood group
        List<StockSummaryDTO> inventoryList = stockManagementService.getStockSummary().stream()
            .filter(item -> "Whole Blood".equalsIgnoreCase(item.getComponentTypeName()))
            .toList();
        
        Map<String, Integer> bloodGroupTotals = inventoryList.stream()
            .collect(Collectors.groupingBy(
                item -> item.getBloodGroup().name(),
                Collectors.summingInt(item -> item.getAvailableCount().intValue())
            ));
            
        // Map to a structure friendly for the frontend
        List<Map<String, Object>> bloodGroups = bloodGroupTotals.entrySet().stream()
            .map(entry -> {
                Map<String, Object> map = new HashMap<>();
                map.put("type", entry.getKey());
                map.put("units", entry.getValue());
                
                int units = entry.getValue();
                String status = "sufficient";
                if (units == 0) status = "critical";
                else if (units < 50) status = "low";
                
                map.put("status", status);
                return map;
            })
            .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("stats", stats);
        response.put("bloodGroups", bloodGroups);

        return ApiResponse.success("Home stats fetched successfully", response);
    }
}
