package org.backend.bbms.repositories;

import org.backend.bbms.entity.Payment;
import org.backend.bbms.entity.BloodRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Payment Repository
 * Data access layer for Payment entity
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    /**
     * Find payment by blood request
     */
    Optional<Payment> findByBloodRequest(BloodRequest bloodRequest);
    
    /**
     * Find payment by blood request ID
     */
    Optional<Payment> findByBloodRequest_RequestId(Long requestId);
    
    /**
     * Find payment by Razorpay order ID
     */
    Optional<Payment> findByRazorpayOrderId(String razorpayOrderId);
    
    /**
     * Find payment by Razorpay payment ID
     */
    Optional<Payment> findByRazorpayPaymentId(String razorpayPaymentId);
    
    /**
     * Find all payments by status
     */
    List<Payment> findByStatus(String status);
    
    /**
     * Find payments within date range
     */
    @Query("SELECT p FROM Payment p WHERE p.paymentDate BETWEEN :startDate AND :endDate")
    List<Payment> findPaymentsBetweenDates(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Get total revenue for a date range
     */
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = 'PAID' AND p.paymentDate BETWEEN :startDate AND :endDate")
    Double getTotalRevenue(LocalDateTime startDate, LocalDateTime endDate);
}
