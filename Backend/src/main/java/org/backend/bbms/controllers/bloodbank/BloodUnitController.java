package org.backend.bbms.controllers.bloodbank;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.ApiResponse;
import org.backend.bbms.DTO.bloodbank.*;
import org.backend.bbms.entity.BloodUnit;
import org.backend.bbms.entity.Donor;
import org.backend.bbms.entity.User;
import org.backend.bbms.services.bloodbank.BloodUnitService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/bloodbank/units")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
public class BloodUnitController {

    private final BloodUnitService bloodUnitService;

    @PostMapping
    public ApiResponse<BloodUnitDTO> registerBloodUnit(
            @Valid @RequestBody BloodUnitCreateDTO dto,
            HttpServletRequest request) {
        log.info("Received request to register blood unit with barcode: {}", dto.getBarcode());
        User currentUser = (User) request.getAttribute("user");
        BloodUnitDTO bloodUnit = bloodUnitService.registerBloodUnit(dto, currentUser);
        return ApiResponse.success("Blood unit registered successfully", bloodUnit);
    }

    @GetMapping
    public ApiResponse<Page<BloodUnitDTO>> getAllBloodUnits(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        log.info("Received request to fetch all blood units - page: {}, size: {}", page, size);
        
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? 
                    Sort.by(sortBy).ascending() : 
                    Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<BloodUnitDTO> bloodUnits = bloodUnitService.getAllBloodUnits(pageable);
        return ApiResponse.success("Blood units fetched successfully", bloodUnits);
    }

    @GetMapping("/{id}")
    public ApiResponse<BloodUnitDTO> getBloodUnitById(@PathVariable Long id) {
        log.info("Received request to fetch blood unit with ID: {}", id);
        BloodUnitDTO bloodUnit = bloodUnitService.getBloodUnitById(id);
        return ApiResponse.success("Blood unit fetched successfully", bloodUnit);
    }

    @GetMapping("/barcode/{barcode}")
    public ApiResponse<BloodUnitDTO> getBloodUnitByBarcode(@PathVariable String barcode) {
        log.info("Received request to fetch blood unit with barcode: {}", barcode);
        BloodUnitDTO bloodUnit = bloodUnitService.getBloodUnitByBarcode(barcode);
        return ApiResponse.success("Blood unit fetched successfully", bloodUnit);
    }

    @GetMapping("/blood-group/{bloodGroup}")
    public ApiResponse<List<BloodUnitDTO>> getBloodUnitsByBloodGroup(
            @PathVariable Donor.BloodGroup bloodGroup) {
        log.info("Received request to fetch blood units by blood group: {}", bloodGroup);
        List<BloodUnitDTO> bloodUnits = bloodUnitService.getBloodUnitsByBloodGroup(bloodGroup);
        return ApiResponse.success("Blood units fetched successfully", bloodUnits);
    }

    @GetMapping("/status/{status}")
    public ApiResponse<List<BloodUnitDTO>> getBloodUnitsByStatus(
            @PathVariable BloodUnit.BloodUnitStatus status) {
        log.info("Received request to fetch blood units by status: {}", status);
        List<BloodUnitDTO> bloodUnits = bloodUnitService.getBloodUnitsByStatus(status);
        return ApiResponse.success("Blood units fetched successfully", bloodUnits);
    }

    @GetMapping("/filter")
    public ApiResponse<List<BloodUnitDTO>> getBloodUnitsByBloodGroupAndStatus(
            @RequestParam Donor.BloodGroup bloodGroup,
            @RequestParam BloodUnit.BloodUnitStatus status) {
        log.info("Received request to fetch blood units by blood group: {} and status: {}", bloodGroup, status);
        List<BloodUnitDTO> bloodUnits = bloodUnitService.getBloodUnitsByBloodGroupAndStatus(bloodGroup, status);
        return ApiResponse.success("Blood units fetched successfully", bloodUnits);
    }

    @GetMapping("/donor/{donorId}")
    public ApiResponse<List<BloodUnitDTO>> getBloodUnitsByDonor(@PathVariable Long donorId) {
        log.info("Received request to fetch blood units by donor ID: {}", donorId);
        List<BloodUnitDTO> bloodUnits = bloodUnitService.getBloodUnitsByDonor(donorId);
        return ApiResponse.success("Blood units fetched successfully", bloodUnits);
    }

    @GetMapping("/expiring")
    public ApiResponse<List<BloodUnitDTO>> getExpiringUnits(
            @RequestParam(defaultValue = "7") int days) {
        log.info("Received request to fetch blood units expiring in {} days", days);
        List<BloodUnitDTO> bloodUnits = bloodUnitService.getExpiringUnits(days);
        return ApiResponse.success("Expiring blood units fetched successfully", bloodUnits);
    }

    @GetMapping("/collection-range")
    public ApiResponse<List<BloodUnitDTO>> getBloodUnitsByCollectionDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("Received request to fetch blood units collected between {} and {}", startDate, endDate);
        List<BloodUnitDTO> bloodUnits = bloodUnitService.getBloodUnitsByCollectionDateRange(startDate, endDate);
        return ApiResponse.success("Blood units fetched successfully", bloodUnits);
    }

    @PutMapping("/{id}")
    public ApiResponse<BloodUnitDTO> updateBloodUnit(
            @PathVariable Long id,
            @Valid @RequestBody BloodUnitUpdateDTO dto,
            HttpServletRequest request) {
        log.info("Received request to update blood unit with ID: {}", id);
        User currentUser = (User) request.getAttribute("user");
        BloodUnitDTO bloodUnit = bloodUnitService.updateBloodUnit(id, dto, currentUser);
        return ApiResponse.success("Blood unit updated successfully", bloodUnit);
    }

    @PutMapping("/{id}/status")
    public ApiResponse<BloodUnitDTO> updateBloodUnitStatus(
            @PathVariable Long id,
            @Valid @RequestBody BloodUnitStatusUpdateDTO dto,
            HttpServletRequest request) {
        log.info("Received request to update status for blood unit ID: {}", id);
        User currentUser = (User) request.getAttribute("user");
        BloodUnitDTO bloodUnit = bloodUnitService.updateBloodUnitStatus(id, dto, currentUser);
        return ApiResponse.success("Blood unit status updated successfully", bloodUnit);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteBloodUnit(
            @PathVariable Long id,
            HttpServletRequest request) {
        log.info("Received request to delete blood unit with ID: {}", id);
        User currentUser = (User) request.getAttribute("user");
        bloodUnitService.deleteBloodUnit(id, currentUser);
        return ApiResponse.success("Blood unit deleted successfully", null);
    }

    @GetMapping("/{id}/history")
    public ApiResponse<List<BloodUnitHistoryDTO>> getBloodUnitHistory(@PathVariable Long id) {
        log.info("Received request to fetch history for blood unit ID: {}", id);
        List<BloodUnitHistoryDTO> history = bloodUnitService.getBloodUnitHistory(id);
        return ApiResponse.success("Blood unit history fetched successfully", history);
    }

    @GetMapping("/stats/count-by-status")
    public ApiResponse<Long> countByStatus(@RequestParam BloodUnit.BloodUnitStatus status) {
        log.info("Received request to count blood units by status: {}", status);
        long count = bloodUnitService.countByStatus(status);
        return ApiResponse.success("Count fetched successfully", count);
    }

    @GetMapping("/stats/available-by-blood-group")
    public ApiResponse<Long> countAvailableByBloodGroup(@RequestParam Donor.BloodGroup bloodGroup) {
        log.info("Received request to count available blood units by blood group: {}", bloodGroup);
        long count = bloodUnitService.countAvailableByBloodGroup(bloodGroup);
        return ApiResponse.success("Count fetched successfully", count);
    }
}
