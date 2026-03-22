package org.backend.bbms.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Payment Success Callback DTO
 * Received from Razorpay after successful payment
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentSuccessBody {
    
    @NotNull(message = "Payment ID is required")
    private Long paymentId;
    
    @NotBlank(message = "Razorpay payment ID is required")
    private String razorpayPaymentId;
    
    @NotNull(message = "Request ID is required")
    private Long requestId;
    
    private String razorpayOrderId; // Optional: for verification
    
    private String razorpaySignature; // Optional: for signature verification
}
