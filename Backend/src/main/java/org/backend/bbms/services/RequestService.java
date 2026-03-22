package org.backend.bbms.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.entity.*;
import org.backend.bbms.enums.RequestStatus;
import org.backend.bbms.exception.BadRequestException;
import org.backend.bbms.exception.ResourceNotFoundException;
import org.backend.bbms.repositories.*;
import org.backend.bbms.services.bloodbank.StockManagementService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Blood Request Service
 * Manages blood request workflow integrated with comprehensive BloodUnit/Component system
 * Includes payment processing and audit logging
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RequestService {

    private final BloodRequestRepository requestRepo;
    private final BloodInventoryRepository inventoryRepo;
    private final HospitalRepository hospitalRepo;
    private final PaymentRepository paymentRepo;
    private final StockManagementService stockManagementService;
    private final AuditService auditService;

    @Value("${blood.price-per-unit:800.0}")
    private double pricePerUnit;

    /**
     * Hospital requests blood
     * Checks availability in comprehensive stock management system
     */
    @Transactional
    public BloodRequest requestBlood(Long hospitalId, String bloodGroup, int units) {
        log.info("Processing blood request - Hospital ID: {}, Blood Group: {}, Units: {}", 
                hospitalId, bloodGroup, units);

        // Validate hospital
        Hospital hospital = hospitalRepo.findById(hospitalId)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital not found with ID: " + hospitalId));

        // Check availability using comprehensive stock management
        int availableUnits = stockManagementService.getAvailableUnits(bloodGroup);
        
        RequestStatus status;
        if (availableUnits >= units) {
            status = RequestStatus.READY_FOR_PAYMENT;
            log.info("Sufficient stock available. Status: READY_FOR_PAYMENT");
        } else {
            status = RequestStatus.WAITING_APPROVAL;
            log.warn("Insufficient stock. Available: {}, Requested: {}. Status: WAITING_APPROVAL", 
                    availableUnits, units);
        }

        // Create blood request
        BloodRequest request = BloodRequest.builder()
                .hospital(hospital)
                .bloodGroup(bloodGroup)
                .unitsRequested(units)
                .status(status.name())
                .requestDate(LocalDateTime.now())
                .build();

        BloodRequest saved = requestRepo.save(request);

        // Audit log
        auditService.logDataModification(
                hospital.getUser() != null ? hospital.getUser().getUsername() : "hospital_" + hospitalId,
                "BloodRequest", saved.getRequestId().toString(), "CREATE",
                String.format("Blood request created: %s, %d units, Status: %s", 
                        bloodGroup, units, status));

        log.info("Blood request created successfully. Request ID: {}", saved.getRequestId());

        return saved;
    }

    /**
     * Blood bank approves request
     * Changes status to READY_FOR_PAYMENT
     */
    @Transactional
    public BloodRequest approveRequest(Long requestId) {
        log.info("Approving blood request ID: {}", requestId);

        BloodRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Blood request not found with ID: " + requestId));

        if (!RequestStatus.WAITING_APPROVAL.name().equals(request.getStatus())) {
            throw new BadRequestException("Only requests with WAITING_APPROVAL status can be approved");
        }

        request.setStatus(RequestStatus.READY_FOR_PAYMENT.name());
        BloodRequest saved = requestRepo.save(request);

        // Audit log
        auditService.logDataAccess("blood_bank", "BloodRequest", requestId.toString(), "APPROVE");

        log.info("Blood request approved successfully. Request ID: {}", requestId);

        return saved;
    }

    /**
     * Reject blood request
     */
    @Transactional
    public BloodRequest rejectRequest(Long requestId, String reason) {
        log.info("Rejecting blood request ID: {}", requestId);

        BloodRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Blood request not found with ID: " + requestId));

        if (RequestStatus.COMPLETED.name().equals(request.getStatus()) || 
            RequestStatus.PAID.name().equals(request.getStatus())) {
            throw new BadRequestException("Cannot reject completed or paid requests");
        }

        request.setStatus(RequestStatus.REJECTED.name());
        BloodRequest saved = requestRepo.save(request);

        // Audit log
        auditService.logDataModification("blood_bank", "BloodRequest", requestId.toString(), "REJECT",
                "Blood request rejected. Reason: " + reason);

        log.info("Blood request rejected. Request ID: {}", requestId);

        return saved;
    }

    /**
     * Create payment entry for approved request
     */
    @Transactional
    public Payment createPayment(Long requestId) {
        log.info("Creating payment for request ID: {}", requestId);

        BloodRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Blood request not found with ID: " + requestId));

        if (!RequestStatus.READY_FOR_PAYMENT.name().equals(request.getStatus())) {
            throw new BadRequestException("Request must be in READY_FOR_PAYMENT status to create payment");
        }

        // Check if payment already exists
        if (paymentRepo.findByBloodRequest_RequestId(requestId).isPresent()) {
            throw new BadRequestException("Payment already exists for this request");
        }

        // Calculate amount
        double amount = request.getUnitsRequested() * pricePerUnit;

        Payment payment = Payment.builder()
                .bloodRequest(request)
                .amount(amount)
                .status("CREATED")
                .paymentDate(LocalDateTime.now())
                .build();

        Payment saved = paymentRepo.save(payment);

        // Audit log
        auditService.logDataModification(
                request.getHospital().getUser() != null ? 
                        request.getHospital().getUser().getUsername() : "hospital",
                "Payment", saved.getPaymentId().toString(), "CREATE",
                String.format("Payment created: ₹%.2f for %d units", amount, request.getUnitsRequested()));

        log.info("Payment created successfully. Payment ID: {}, Amount: ₹{}", 
                saved.getPaymentId(), amount);

        return saved;
    }

    /**
     * Complete order after successful payment
     * Deducts stock from comprehensive blood management system
     */
    @Transactional
    public void completeOrder(Long requestId) {
        log.info("Completing order for request ID: {}", requestId);

        BloodRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Blood request not found with ID: " + requestId));

        // Verify payment exists and is paid
        Payment payment = paymentRepo.findByBloodRequest_RequestId(requestId)
                .orElseThrow(() -> new BadRequestException("Payment not found for this request"));

        if (!"PAID".equals(payment.getStatus())) {
            throw new BadRequestException("Payment must be completed before order completion");
        }

        // Deduct stock using comprehensive stock management
        try {
            stockManagementService.issueBlood(
                    request.getBloodGroup(), 
                    request.getUnitsRequested(),
                    "Hospital Request #" + requestId
            );
        } catch (Exception e) {
            log.error("Failed to issue blood for request {}: {}", requestId, e.getMessage());
            throw new BadRequestException("Failed to issue blood: " + e.getMessage());
        }

        // Update request status
        request.setStatus(RequestStatus.COMPLETED.name());
        requestRepo.save(request);

        // Audit log
        auditService.logDataModification(
                request.getHospital().getUser() != null ? 
                        request.getHospital().getUser().getUsername() : "hospital",
                "BloodRequest", requestId.toString(), "COMPLETE",
                String.format("Order completed: %s, %d units issued", 
                        request.getBloodGroup(), request.getUnitsRequested()));

        log.info("Order completed successfully. Request ID: {}", requestId);
    }

    /**
     * Get request by ID
     */
    @Transactional(readOnly = true)
    public BloodRequest getRequestById(Long requestId) {
        return requestRepo.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Blood request not found with ID: " + requestId));
    }
}
