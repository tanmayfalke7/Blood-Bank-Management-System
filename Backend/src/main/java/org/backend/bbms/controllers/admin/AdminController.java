package org.backend.bbms.controllers.admin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.ApiResponse;
import org.backend.bbms.DTO.admin.*;
import org.backend.bbms.entity.User;
import org.backend.bbms.services.admin.AdminService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    // --- DASHBOARD ---
    @GetMapping("/dashboard")
    public ApiResponse<DashboardStatsDTO> getDashboardStats() {
        log.info("Received request to fetch dashboard stats");
        DashboardStatsDTO stats = adminService.getDashboardStats();
        return ApiResponse.success("Dashboard statistics fetched successfully", stats);
    }

    // --- USERS ---
    @GetMapping("/users")
    public ApiResponse<List<UserDTO>> getAllUsers() {
        log.info("Received request to fetch all users");
        List<UserDTO> users = adminService.getAllUsers();
        return ApiResponse.success("Users fetched successfully", users);
    }

    @PutMapping("/users/{id}/status")
    public ApiResponse<Void> updateUserStatus(@PathVariable Long id,
                                              @Valid @RequestBody UpdateUserStatusDTO dto,
                                              HttpServletRequest request) {
        log.info("Received request to update status for user id: {}", id);
        User currentUser = (User) request.getAttribute("user");
        adminService.updateUserStatus(id, dto.getActive(), currentUser);
        return ApiResponse.success("User status updated successfully", null);
    }

    @PutMapping("/users/{id}/role")
    public ApiResponse<Void> updateUserRole(@PathVariable Long id, @Valid @RequestBody UpdateUserRoleDTO dto) {
        log.info("Received request to update role for user id: {}", id);
        adminService.updateUserRole(id, dto.getRole());
        return ApiResponse.success("User role updated successfully", null);
    }

    // --- BLOOD REQUESTS ---
    @GetMapping("/requests")
    public ApiResponse<List<BloodRequestDTO>> getAllRequests() {
        log.info("Received request to fetch all blood requests");
        List<BloodRequestDTO> requests = adminService.getAllRequests();
        return ApiResponse.success("Blood requests fetched successfully", requests);
    }

    @PutMapping("/requests/{id}/approve")
    public ApiResponse<Void> approveRequest(@PathVariable Long id) {
        log.info("Received request to approve blood request id: {}", id);
        adminService.approveRequest(id);
        return ApiResponse.success("Blood request approved successfully", null);
    }

    @PutMapping("/requests/{id}/reject")
    public ApiResponse<Void> rejectRequest(@PathVariable Long id) {
        log.info("Received request to reject blood request id: {}", id);
        adminService.rejectRequest(id);
        return ApiResponse.success("Blood request rejected successfully", null);
    }

    // --- INVENTORY ---
    @GetMapping("/inventory")
    public ApiResponse<List<InventoryDTO>> getAllInventory() {
        log.info("Received request to fetch all inventory");
        List<InventoryDTO> inventory = adminService.getAllInventory();
        return ApiResponse.success("Inventory fetched successfully", inventory);
    }

    @PostMapping("/inventory")
    public ApiResponse<Void> addInventory(@Valid @RequestBody InventoryDTO dto) {
        log.info("Received request to add new inventory for blood group: {}", dto.getBloodGroup());
        adminService.addInventory(dto);
        return ApiResponse.success("Inventory added successfully", null);
    }

    @PutMapping("/inventory/{id}")
    public ApiResponse<Void> updateInventory(@PathVariable Long id, @Valid @RequestBody InventoryDTO dto) {
        log.info("Received request to update inventory id: {}", id);
        adminService.updateInventory(id, dto);
        return ApiResponse.success("Inventory updated successfully", null);
    }

    @DeleteMapping("/inventory/{id}")
    public ApiResponse<Void> deleteInventory(@PathVariable Long id) {
        log.info("Received request to delete inventory id: {}", id);
        adminService.deleteInventory(id);
        return ApiResponse.success("Inventory deleted successfully", null);
    }

}
