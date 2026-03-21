package org.backend.bbms.services;

import lombok.RequiredArgsConstructor;
import org.backend.bbms.entity.BloodInventory;
import org.backend.bbms.entity.BloodRequest;
import org.backend.bbms.entity.Hospital;
import org.backend.bbms.entity.Payment;
import org.backend.bbms.enums.RequestStatus;
import org.backend.bbms.repositories.BloodInventoryRepository;
import org.backend.bbms.repositories.BloodRequestRepository;
import org.backend.bbms.repositories.HospitalRepository;
import org.backend.bbms.repositories.PaymentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RequestService {

    private final BloodRequestRepository requestRepo;
    private final BloodInventoryRepository inventoryRepo;
    private final HospitalRepository hospitalRepo;
    private final PaymentRepository paymentRepo;

    private final double PRICE_PER_UNIT = 800;

    // ===============================
    // 1. Hospital Request Blood
    // ===============================

    public BloodRequest requestBlood(
            Long hospitalId,
            String bloodGroup,
            int units
    ) {

        Hospital hospital =
                hospitalRepo.findById(hospitalId)
                        .orElseThrow();

        BloodInventory inventory =
                inventoryRepo.findByBloodGroup(bloodGroup)
                        .orElseThrow();

        RequestStatus status;

        if (inventory.getQuantityUnits() >= units) {
            status = RequestStatus.READY_FOR_PAYMENT;
        } else {
            status = RequestStatus.WAITING_APPROVAL;
        }

        BloodRequest request = BloodRequest.builder()
                .hospital(hospital)
                .bloodGroup(bloodGroup)
                .unitsRequested(units)
                .status(String.valueOf(status))
                .requestDate(LocalDateTime.now())
                .build();

        return requestRepo.save(request);
    }


    // ===============================
    // 2. BloodBank Approve Request
    // ===============================

    public BloodRequest approveRequest(Long requestId) {

        BloodRequest req =
                requestRepo.findById(requestId)
                        .orElseThrow();

        req.setStatus(String.valueOf(RequestStatus.READY_FOR_PAYMENT));

        return requestRepo.save(req);
    }


    // ===============================
    // 3. Create Payment Entry
    // ===============================

    public Payment createPayment(Long requestId) {

        BloodRequest req =
                requestRepo.findById(requestId)
                        .orElseThrow();

        double amount =
                req.getUnitsRequested() * PRICE_PER_UNIT;

        Payment payment = Payment.builder()
                .bloodRequest(req)
                .amount(amount)
                .status("CREATED")
                .paymentDate(LocalDateTime.now())
                .build();

        return paymentRepo.save(payment);
    }


    // ===============================
    // 4. After Payment Success
    // ===============================

    public void completeOrder(Long requestId) {

        BloodRequest req =
                requestRepo.findById(requestId)
                        .orElseThrow();

        BloodInventory inventory =
                inventoryRepo
                        .findByBloodGroup(req.getBloodGroup())
                        .orElseThrow();

        inventory.setQuantityUnits(
                inventory.getQuantityUnits()
                        - req.getUnitsRequested()
        );

        req.setStatus(String.valueOf(RequestStatus.COMPLETED));

        inventoryRepo.save(inventory);
        requestRepo.save(req);
    }

}