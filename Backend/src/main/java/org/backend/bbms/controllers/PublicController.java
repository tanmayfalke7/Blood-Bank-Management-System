package org.backend.bbms.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.ApiResponse;
import org.backend.bbms.DTO.admin.DashboardStatsDTO;
import org.backend.bbms.DTO.admin.InventoryDTO;
import org.backend.bbms.services.admin.AdminService;
import org.springframework.web.bind.annotation.CrossOrigin;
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
@CrossOrigin(origins = "*")
@Slf4j
public class PublicController {

    private final AdminService adminService;

    @GetMapping("/home-stats")
    public ApiResponse<Map<String, Object>> getHomeStats() {
        log.info("Fetching public home stats");
        
        // 1. Get dashboard statistics
        DashboardStatsDTO stats = adminService.getDashboardStats();
        
        // 2. Get blood inventory and aggregate by blood group
        List<InventoryDTO> inventoryList = adminService.getAllInventory();
        
        Map<String, Integer> bloodGroupTotals = inventoryList.stream()
            .collect(Collectors.groupingBy(
                InventoryDTO::getBloodGroup,
                Collectors.summingInt(InventoryDTO::getQuantityUnits)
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
