package org.backend.bbms.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.ApiResponse;
import org.backend.bbms.DTO.HospitalRequestBody;
import org.backend.bbms.DTO.PaymentSuccessBody;
import org.backend.bbms.entity.BloodRequest;
import org.backend.bbms.entity.Payment;
import org.backend.bbms.entity.User;
import org.backend.bbms.enums.RequestStatus;
import org.backend.bbms.repositories.BloodRequestRepository;
import org.backend.bbms.repositories.PaymentRepository;
import org.backend.bbms.services.RazorpayService;
import org.backend.bbms.services.RequestService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Blood Request Controller
 * Manages blood request workflow and payment processing
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
@CrossOrigin(origins = "*")
@Slf4j
public class RequestController {

    private final RequestService requestService;
    private final BloodRequestRepository requestRepo;
    private final RazorpayService razorpayService;
    private final PaymentRepository paymentRepo;

    // ===============================
    // Hospital Endpoints
    // ===============================

    /**
     * Hospital requests blood
     */
    @PostMapping("/hospital/request")
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<?> requestBlood(@Valid @RequestBody HospitalRequestBody body,
                                          HttpServletRequest request) {
        log.info("Hospital requesting blood: {} units of {}", body.getUnits(), body.getBloodGroup());
        User currentUser = (User) request.getAttribute("user");
        
        BloodRequest bloodRequest = requestService.requestBlood(
                body.getHospitalId(), 
                body.getBloodGroup(), 
                body.getUnits(),
                body.getComponentType(),
                body.getUrgency(),
                body.getNotes(),
                currentUser
        );
        
        return ResponseEntity.status(201)
                .body(ApiResponse.success("Blood request created successfully", bloodRequest));
    }

    /**
     * Get hospital's orders
     */
    @GetMapping("/hospital/orders/{hospitalId}")
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<?> getOrders(@PathVariable Long hospitalId) {
        log.info("Fetching orders for hospital ID: {}", hospitalId);
        
        List<BloodRequest> orders = requestRepo.findByHospital_HospitalId(hospitalId);
        
        return ResponseEntity.ok(ApiResponse.success(
                "Orders retrieved successfully", orders));
    }

    /**
     * Create payment for approved request
     */
    @PostMapping("/hospital/pay/{requestId}")
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<?> createPayment(@PathVariable Long requestId) {
        log.info("Creating payment for request ID: {}", requestId);
        
        Payment payment = requestService.createPayment(requestId);
        
        return ResponseEntity.ok(ApiResponse.success(
                "Payment created successfully", payment));
    }

    /**
     * Create Razorpay order
     */
    @PostMapping("/hospital/razorpay/{requestId}")
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<?> createRazorpayOrder(@PathVariable Long requestId) {
        log.info("Creating Razorpay order for request ID: {}", requestId);
        
        try {
            Payment payment = requestService.createPayment(requestId);
            Payment razorpayOrder = razorpayService.createOrder(payment);
            
            return ResponseEntity.ok(ApiResponse.success(
                    "Razorpay order created successfully", razorpayOrder));
                    
        } catch (Exception e) {
            log.error("Failed to create Razorpay order: {}", e.getMessage());
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Failed to create Razorpay order: " + e.getMessage()));
        }
    }

    /**
     * Payment success callback
     */
    @PostMapping("/hospital/payment-success")
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<?> paymentSuccess(@Valid @RequestBody PaymentSuccessBody body) {
        log.info("Processing payment success for payment ID: {}", body.getPaymentId());
        
        try {
            // Mark payment as paid
            razorpayService.markPaid(body.getPaymentId(), body.getRazorpayPaymentId());
            
            // Complete the order
            requestService.completeOrder(body.getRequestId());
            
            return ResponseEntity.ok(ApiResponse.success(
                    "Payment successful and order completed", null));
                    
        } catch (Exception e) {
            log.error("Payment success processing failed: {}", e.getMessage());
            return ResponseEntity.status(500)
                    .body(ApiResponse.error("Payment processing failed: " + e.getMessage()));
        }
    }

    /**
     * Complete order after payment
     */
    @PostMapping("/hospital/complete/{requestId}")
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<?> completeOrder(@PathVariable Long requestId) {
        log.info("Completing order for request ID: {}", requestId);
        
        requestService.completeOrder(requestId);
        
        return ResponseEntity.ok(ApiResponse.success(
                "Order completed successfully", null));
    }

    // ===============================
    // Blood Bank Endpoints
    // ===============================

    /**
     * Get all waiting requests (for blood bank approval)
     */
    @GetMapping("/bloodbank/requests")
    @PreAuthorize("hasAnyRole('BLOOD_BANK','RECEPTIONIST')")
    public ResponseEntity<?> getWaitingRequests() {
        log.info("Fetching waiting approval requests");
        
        List<BloodRequest> requests = requestRepo.findByStatus(RequestStatus.WAITING_APPROVAL.name());
        
        return ResponseEntity.ok(ApiResponse.success(
                "Waiting requests retrieved successfully", requests));
    }

    /**
     * Get all requests (for blood bank)
     */
    @GetMapping("/bloodbank/all-requests")
    @PreAuthorize("hasAnyRole('BLOOD_BANK','RECEPTIONIST')")
    public ResponseEntity<?> getAllRequests() {
        log.info("Fetching all blood requests");
        
        List<BloodRequest> requests = requestRepo.findAll();
        
        return ResponseEntity.ok(ApiResponse.success(
                "All requests retrieved successfully", requests));
    }

    /**
     * Approve blood request
     */
    @PostMapping("/bloodbank/approve/{id}")
    @PreAuthorize("hasAnyRole('BLOOD_BANK','RECEPTIONIST')")
    public ResponseEntity<?> approveRequest(@PathVariable Long id) {
        log.info("Approving request ID: {}", id);
        
        BloodRequest approved = requestService.approveRequest(id);
        
        return ResponseEntity.ok(ApiResponse.success(
                "Request approved successfully", approved));
    }

    /**
     * Reject blood request
     */
    @PostMapping("/bloodbank/reject/{id}")
    @PreAuthorize("hasAnyRole('BLOOD_BANK','RECEPTIONIST')")
    public ResponseEntity<?> rejectRequest(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "Insufficient stock") String reason
    ) {
        log.info("Rejecting request ID: {}", id);
        
        BloodRequest rejected = requestService.rejectRequest(id, reason);
        
        return ResponseEntity.ok(ApiResponse.success(
                "Request rejected successfully", rejected));
    }

    // ===============================
    // Common Endpoints
    // ===============================

    /**
     * Get request by ID
     */
    @GetMapping("/request/{id}")
    @PreAuthorize("hasAnyRole('HOSPITAL', 'BLOOD_BANK', 'ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<?> getRequestById(@PathVariable Long id) {
        log.info("Fetching request ID: {}", id);
        
        BloodRequest request = requestService.getRequestById(id);
        
        return ResponseEntity.ok(ApiResponse.success(
                "Request retrieved successfully", request));
    }

    /**
     * Get payment by request ID
     */
    @GetMapping("/payment/request/{requestId}")
    @PreAuthorize("hasAnyRole('HOSPITAL', 'BLOOD_BANK', 'ADMIN', 'RECEPTIONIST')")
    public ResponseEntity<?> getPaymentByRequestId(@PathVariable Long requestId) {
        log.info("Fetching payment for request ID: {}", requestId);
        
        Payment payment = paymentRepo.findByBloodRequest_RequestId(requestId)
                .orElse(null);
        
        if (payment == null) {
            return ResponseEntity.ok(ApiResponse.success(
                    "No payment found for this request", null));
        }
        
        return ResponseEntity.ok(ApiResponse.success(
                "Payment retrieved successfully", payment));
    }
}
