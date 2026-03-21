package org.backend.bbms.DTO;

import lombok.Data;

@Data
public class PaymentSuccessBody {
    private Long paymentId;
    private String razorpayPaymentId;
    private Long requestId;
}

