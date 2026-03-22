package org.backend.bbms.enums;

/**
 * Blood Request Status Enum
 * Represents the lifecycle of a blood request from hospital
 */
public enum RequestStatus {
    
    /**
     * Initial state when request is created
     */
    PENDING,
    
    /**
     * Request is waiting for blood bank approval
     * (when requested units are not immediately available)
     */
    WAITING_APPROVAL,
    
    /**
     * Request is approved and ready for payment
     */
    READY_FOR_PAYMENT,
    
    /**
     * Payment has been completed
     */
    PAID,
    
    /**
     * Request is fulfilled and completed
     */
    COMPLETED,
    
    /**
     * Request was rejected by blood bank
     */
    REJECTED
}
