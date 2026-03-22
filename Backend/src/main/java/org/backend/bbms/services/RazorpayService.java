package org.backend.bbms.services;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.entity.Payment;
import org.backend.bbms.exception.BadRequestException;
import org.backend.bbms.exception.ResourceNotFoundException;
import org.backend.bbms.repositories.PaymentRepository;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Razorpay Payment Service
 * Handles Razorpay payment gateway integration with audit logging
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RazorpayService {

    private final RazorpayClient razorpayClient;
    private final PaymentRepository paymentRepo;
    private final AuditService auditService;

    /**
     * Create Razorpay order for payment
     */
    @Transactional
    public Payment createOrder(Payment payment) throws RazorpayException {
        log.info("Creating Razorpay order for payment ID: {}", payment.getPaymentId());

        if (payment.getRazorpayOrderId() != null) {
            log.warn("Razorpay order already exists for payment ID: {}", payment.getPaymentId());
            return payment;
        }

        try {
            // Create order options
            JSONObject options = new JSONObject();
            options.put("amount", (int) (payment.getAmount() * 100)); // Amount in paise
            options.put("currency", "INR");
            options.put("receipt", "req_" + payment.getPaymentId());
            
            // Add notes for tracking
            JSONObject notes = new JSONObject();
            notes.put("payment_id", payment.getPaymentId());
            notes.put("request_id", payment.getBloodRequest().getRequestId());
            notes.put("hospital_id", payment.getBloodRequest().getHospital().getHospitalId());
            options.put("notes", notes);

            // Create order via Razorpay API
            Order order = razorpayClient.orders.create(options);

            // Update payment with Razorpay order ID
            payment.setRazorpayOrderId(order.get("id"));
            Payment saved = paymentRepo.save(payment);

            // Audit log
            auditService.logDataModification(
                    payment.getBloodRequest().getHospital().getUser() != null ?
                            payment.getBloodRequest().getHospital().getUser().getUsername() : "hospital",
                    "Payment", payment.getPaymentId().toString(), "RAZORPAY_ORDER_CREATE",
                    String.format("Razorpay order created: %s, Amount: ₹%.2f", 
                            order.get("id"), payment.getAmount()));

            log.info("Razorpay order created successfully: {}", order.get("id").toString());

            return saved;

        } catch (RazorpayException e) {
            log.error("Failed to create Razorpay order for payment {}: {}", 
                    payment.getPaymentId(), e.getMessage());
            
            auditService.logSecurityEvent("RAZORPAY_ORDER_FAILED",
                    payment.getBloodRequest().getHospital().getUser() != null ?
                            payment.getBloodRequest().getHospital().getUser().getUsername() : "hospital",
                    "Razorpay order creation failed: " + e.getMessage(), "ERROR");
            
            throw e;
        }
    }

    /**
     * Mark payment as paid after successful Razorpay payment
     */
    @Transactional
    public void markPaid(Long paymentId, String razorpayPaymentId) {
        log.info("Marking payment as PAID - Payment ID: {}, Razorpay Payment ID: {}", 
                paymentId, razorpayPaymentId);

        Payment payment = paymentRepo.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with ID: " + paymentId));

        if ("PAID".equals(payment.getStatus())) {
            log.warn("Payment {} is already marked as PAID", paymentId);
            return;
        }

        // Update payment status
        payment.setStatus("PAID");
        payment.setRazorpayPaymentId(razorpayPaymentId);
        paymentRepo.save(payment);

        // Audit log
        auditService.logDataModification(
                payment.getBloodRequest().getHospital().getUser() != null ?
                        payment.getBloodRequest().getHospital().getUser().getUsername() : "hospital",
                "Payment", paymentId.toString(), "PAYMENT_SUCCESS",
                String.format("Payment completed: ₹%.2f, Razorpay Payment ID: %s", 
                        payment.getAmount(), razorpayPaymentId));

        log.info("Payment marked as PAID successfully");
    }

    /**
     * Verify Razorpay payment signature (optional security measure)
     */
    public boolean verifyPaymentSignature(String orderId, String paymentId, String signature) {
        try {
            // Razorpay signature verification logic
            // This is a placeholder - implement actual signature verification
            log.info("Verifying payment signature for order: {}", orderId);
            
            // TODO: Implement signature verification using Razorpay Utils
            // String generatedSignature = HmacUtils.hmacSha256Hex(secret, orderId + "|" + paymentId);
            // return generatedSignature.equals(signature);
            
            return true; // For now, return true
            
        } catch (Exception e) {
            log.error("Payment signature verification failed: {}", e.getMessage());
            auditService.logSuspiciousActivity("system", "unknown", 
                    "PAYMENT_SIGNATURE_VERIFICATION_FAILED",
                    "Payment signature verification failed for order: " + orderId);
            return false;
        }
    }

    /**
     * Get payment by Razorpay order ID
     */
    @Transactional(readOnly = true)
    public Payment getPaymentByRazorpayOrderId(String razorpayOrderId) {
        return paymentRepo.findByRazorpayOrderId(razorpayOrderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment not found for Razorpay order ID: " + razorpayOrderId));
    }

    /**
     * Handle payment failure
     */
    @Transactional
    public void markPaymentFailed(Long paymentId, String reason) {
        log.warn("Marking payment as FAILED - Payment ID: {}, Reason: {}", paymentId, reason);

        Payment payment = paymentRepo.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with ID: " + paymentId));

        payment.setStatus("FAILED");
        paymentRepo.save(payment);

        // Audit log
        auditService.logSecurityEvent("PAYMENT_FAILED",
                payment.getBloodRequest().getHospital().getUser() != null ?
                        payment.getBloodRequest().getHospital().getUser().getUsername() : "hospital",
                "Payment failed: " + reason, "WARN");

        log.info("Payment marked as FAILED");
    }
}
