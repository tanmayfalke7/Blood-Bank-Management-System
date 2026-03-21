package org.backend.bbms.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;

    @OneToOne
    @JoinColumn(name = "request_id")
    private BloodRequest bloodRequest;

    private double amount;

    private String status;
    // CREATED, PAID, FAILED

    private String razorpayOrderId;

    private String razorpayPaymentId;

    private LocalDateTime paymentDate;

}