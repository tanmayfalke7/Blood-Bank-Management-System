package org.backend.bbms.controllers;

import lombok.RequiredArgsConstructor;
import org.backend.bbms.DTO.HospitalRequestBody;
import org.backend.bbms.DTO.PaymentSuccessBody;
import org.backend.bbms.entity.BloodRequest;
import org.backend.bbms.entity.Payment;
import org.backend.bbms.enums.RequestStatus;
import org.backend.bbms.repositories.BloodRequestRepository;
import org.backend.bbms.repositories.PaymentRepository;
import org.backend.bbms.services.RazorpayService;
import org.backend.bbms.services.RequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class RequestController {

    private final RequestService requestService;
    private final BloodRequestRepository requestRepo;

    @Autowired
    private RazorpayService razorpayService;

    @Autowired
    private PaymentRepository paymentRepo;

    // ===============================
    // 1. Hospital Request Blood
    // ===============================

    @PostMapping("/hospital/request")
    public BloodRequest requestBlood(@RequestBody HospitalRequestBody body) {
        return requestService.requestBlood(body.getHospitalId(), body.getBloodGroup(), body.getUnits());
    }


    // ===============================
    // 2. Hospital Dashboard Orders
    // ===============================

    @GetMapping("/hospital/orders/{hospitalId}")
    public List<BloodRequest> getOrders(
            @PathVariable Long hospitalId
    ) {

        return requestRepo
                .findByHospital_HospitalId(hospitalId);
    }


    // ===============================
    // 3. BloodBank See Waiting Requests
    // ===============================

    @GetMapping("/bloodbank/requests")
    public List<BloodRequest> getWaitingRequests() {

        return requestRepo
                .findByStatus(RequestStatus.WAITING_APPROVAL);
    }


    // ===============================
    // 4. BloodBank Approve Request
    // ===============================

    @PostMapping("/bloodbank/approve/{id}")
    public BloodRequest approveRequest(
            @PathVariable Long id
    ) {

        return requestService.approveRequest(id);
    }


    // ===============================
    // 5. Create Payment
    // ===============================

    @PostMapping("/hospital/pay/{requestId}")
    public Payment createPayment(
            @PathVariable Long requestId
    ) {

        return requestService.createPayment(requestId);
    }


    // ===============================
    // 6. After Payment Success
    // ===============================

    @PostMapping("/hospital/complete/{requestId}")
    public String completeOrder(
            @PathVariable Long requestId
    ) {

        requestService.completeOrder(requestId);

        return "Order Completed";
    }

    //  create razorpay order
    @PostMapping("/hospital/razorpay/{requestId}")
    public Payment createRazorpayOrder(
            @PathVariable Long requestId
    ) throws Exception {

        Payment payment =
                requestService.createPayment(requestId);

        return razorpayService.createOrder(payment);
    }

    //    verify payment
    @PostMapping("/hospital/payment-success")
    public String paymentSuccess(@RequestBody PaymentSuccessBody body) {
        razorpayService.markPaid(body.getPaymentId(), body.getRazorpayPaymentId());
        requestService.completeOrder(body.getRequestId());
        return "Payment success & order completed";
    }

}