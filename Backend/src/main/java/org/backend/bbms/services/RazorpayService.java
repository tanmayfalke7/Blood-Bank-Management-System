package org.backend.bbms.services;

import com.razorpay.*;
import lombok.RequiredArgsConstructor;
import org.backend.bbms.entity.Payment;
import org.backend.bbms.repositories.PaymentRepository;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RazorpayService {

    private final RazorpayClient razorpayClient;
    private final PaymentRepository paymentRepo;

    // CREATE ORDER
    public Payment createOrder(Payment payment)
            throws Exception {

        JSONObject options = new JSONObject();

        options.put("amount",
                (int) (payment.getAmount() * 100));

        options.put("currency", "INR");

        options.put("receipt",
                "req_" + payment.getPaymentId());

        Order order =
                razorpayClient.orders.create(options);

        payment.setRazorpayOrderId(
                order.get("id"));

        return paymentRepo.save(payment);
    }


    // VERIFY PAYMENT

    public void markPaid(
            Long paymentId,
            String razorpayPaymentId
    ) {

        Payment p =
                paymentRepo.findById(paymentId)
                        .orElseThrow();

        p.setStatus("PAID");
        p.setRazorpayPaymentId(razorpayPaymentId);

        paymentRepo.save(p);
    }

}