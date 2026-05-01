package org.backend.bbms.controllers.bloodbank;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.ApiResponse;
import org.backend.bbms.DTO.bloodbank.*;
import org.backend.bbms.entity.User;
import org.backend.bbms.services.bloodbank.BloodTransferService;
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
@RequestMapping("/api/bloodbank/transfers")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasAnyRole('ADMIN', 'BLOOD_BANK', 'RECEPTIONIST')")
public class BloodTransferController {

    private final BloodTransferService bloodTransferService;

    /**
     * Create a new blood transfer
     */
    @PostMapping
    public ResponseEntity<ApiResponse<BloodTransferDTO>> createTransfer(
            @Valid @RequestBody BloodTransferCreateDTO createDTO,
            HttpServletRequest request) {
        log.info("Creating new transfer from {} to {}", createDTO.getSourceBloodBank(), createDTO.getDestinationBloodBank());
        User currentUser = (User) request.getAttribute("user");
        BloodTransferDTO transfer = bloodTransferService.createTransfer(createDTO, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Transfer created successfully", transfer));
    }

    /**
     * Get transfer by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BloodTransferDTO>> getTransferById(@PathVariable Long id) {
        log.info("Fetching transfer with ID: {}", id);
        BloodTransferDTO transfer = bloodTransferService.getTransferById(id);
        return ResponseEntity.ok(ApiResponse.success("Transfer retrieved successfully", transfer));
    }

    /**
     * Get all transfers with pagination
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<BloodTransferDTO>>> getAllTransfers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "transferDate") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        log.info("Fetching all transfers - page: {}, size: {}", page, size);
        
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<BloodTransferDTO> transfers = bloodTransferService.getAllTransfers(pageable);
        return ResponseEntity.ok(ApiResponse.success("Transfers retrieved successfully", transfers));
    }

    /**
     * Get transfers by type (OUTGOING or INCOMING)
     */
    @GetMapping("/type/{type}")
    public ResponseEntity<ApiResponse<Page<BloodTransferDTO>>> getTransfersByType(
            @PathVariable String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("Fetching transfers by type: {}", type);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("transferDate").descending());
        Page<BloodTransferDTO> transfers = bloodTransferService.getTransfersByType(type, pageable);
        
        return ResponseEntity.ok(ApiResponse.success("Transfers retrieved successfully", transfers));
    }

    /**
     * Get transfers by status
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<Page<BloodTransferDTO>>> getTransfersByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("Fetching transfers by status: {}", status);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("transferDate").descending());
        Page<BloodTransferDTO> transfers = bloodTransferService.getTransfersByStatus(status, pageable);
        
        return ResponseEntity.ok(ApiResponse.success("Transfers retrieved successfully", transfers));
    }

    /**
     * Get transfers by date range
     */
    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<Page<BloodTransferDTO>>> getTransfersByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("Fetching transfers between {} and {}", startDate, endDate);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("transferDate").descending());
        Page<BloodTransferDTO> transfers = bloodTransferService.getTransfersByDateRange(startDate, endDate, pageable);
        
        return ResponseEntity.ok(ApiResponse.success("Transfers retrieved successfully", transfers));
    }

    /**
     * Get outgoing transfers
     */
    @GetMapping("/outgoing")
    public ResponseEntity<ApiResponse<Page<BloodTransferDTO>>> getOutgoingTransfers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("Fetching outgoing transfers");
        
        Pageable pageable = PageRequest.of(page, size);
        Page<BloodTransferDTO> transfers = bloodTransferService.getOutgoingTransfers(pageable);
        
        return ResponseEntity.ok(ApiResponse.success("Outgoing transfers retrieved successfully", transfers));
    }

    /**
     * Get incoming transfers
     */
    @GetMapping("/incoming")
    public ResponseEntity<ApiResponse<Page<BloodTransferDTO>>> getIncomingTransfers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("Fetching incoming transfers");
        
        Pageable pageable = PageRequest.of(page, size);
        Page<BloodTransferDTO> transfers = bloodTransferService.getIncomingTransfers(pageable);
        
        return ResponseEntity.ok(ApiResponse.success("Incoming transfers retrieved successfully", transfers));
    }

    /**
     * Update transfer status
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<BloodTransferDTO>> updateTransferStatus(
            @PathVariable Long id,
            @Valid @RequestBody TransferStatusUpdateDTO statusUpdateDTO,
            HttpServletRequest request) {
        log.info("Updating transfer {} status to {}", id, statusUpdateDTO.getStatus());
        User currentUser = (User) request.getAttribute("user");
        BloodTransferDTO transfer = bloodTransferService.updateTransferStatus(id, statusUpdateDTO, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Transfer status updated successfully", transfer));
    }

    /**
     * Receive transfer
     */
    @PostMapping("/{id}/receive")
    public ResponseEntity<ApiResponse<BloodTransferDTO>> receiveTransfer(
            @PathVariable Long id,
            @Valid @RequestBody TransferReceiveDTO receiveDTO,
            HttpServletRequest request) {
        log.info("Receiving transfer {}", id);
        User currentUser = (User) request.getAttribute("user");
        BloodTransferDTO transfer = bloodTransferService.receiveTransfer(id, receiveDTO, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Transfer received successfully", transfer));
    }

    /**
     * Get pending transfers
     */
    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<BloodTransferDTO>>> getPendingTransfers() {
        log.info("Fetching pending transfers");
        List<BloodTransferDTO> transfers = bloodTransferService.getPendingTransfers();
        return ResponseEntity.ok(ApiResponse.success("Pending transfers retrieved successfully", transfers));
    }

    /**
     * Get in-transit transfers
     */
    @GetMapping("/in-transit")
    public ResponseEntity<ApiResponse<List<BloodTransferDTO>>> getInTransitTransfers() {
        log.info("Fetching in-transit transfers");
        List<BloodTransferDTO> transfers = bloodTransferService.getInTransitTransfers();
        return ResponseEntity.ok(ApiResponse.success("In-transit transfers retrieved successfully", transfers));
    }

    /**
     * Get transfer statistics
     */
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<TransferStatisticsDTO>> getTransferStatistics() {
        log.info("Fetching transfer statistics");
        TransferStatisticsDTO stats = bloodTransferService.getTransferStatistics();
        return ResponseEntity.ok(ApiResponse.success("Transfer statistics retrieved successfully", stats));
    }
}
