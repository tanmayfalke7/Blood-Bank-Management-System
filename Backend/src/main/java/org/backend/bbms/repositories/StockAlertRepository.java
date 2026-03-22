package org.backend.bbms.repositories;

import org.backend.bbms.entity.Donor;
import org.backend.bbms.entity.StockAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockAlertRepository extends JpaRepository<StockAlert, Long> {
    
    List<StockAlert> findByAlertType(StockAlert.AlertType alertType);
    
    List<StockAlert> findBySeverity(StockAlert.Severity severity);
    
    List<StockAlert> findByIsAcknowledged(Boolean isAcknowledged);
    
    @Query("SELECT sa FROM StockAlert sa WHERE sa.isAcknowledged = false ORDER BY sa.severity DESC, sa.createdAt DESC")
    List<StockAlert> findUnacknowledgedAlerts();
    
    @Query("SELECT sa FROM StockAlert sa WHERE sa.isAcknowledged = false AND sa.severity = :severity " +
           "ORDER BY sa.createdAt DESC")
    List<StockAlert> findUnacknowledgedBySeverity(@Param("severity") StockAlert.Severity severity);
    
    @Query("SELECT sa FROM StockAlert sa WHERE sa.bloodGroup = :bloodGroup AND sa.isAcknowledged = false " +
           "ORDER BY sa.severity DESC, sa.createdAt DESC")
    List<StockAlert> findUnacknowledgedByBloodGroup(@Param("bloodGroup") Donor.BloodGroup bloodGroup);
    
    @Query("SELECT COUNT(sa) FROM StockAlert sa WHERE sa.isAcknowledged = false")
    long countUnacknowledged();
    
    @Query("SELECT COUNT(sa) FROM StockAlert sa WHERE sa.isAcknowledged = false AND sa.severity = 'CRITICAL'")
    long countCriticalUnacknowledged();
    
    @Query("SELECT sa FROM StockAlert sa ORDER BY sa.createdAt DESC")
    List<StockAlert> findAllOrderByCreatedAtDesc();

    // Expiry alert queries
    boolean existsByAlertTypeAndBloodGroupAndComponentTypeIsNull(StockAlert.AlertType alertType, Donor.BloodGroup bloodGroup);
    
    boolean existsByAlertTypeAndBloodGroupAndComponentType_ComponentTypeId(StockAlert.AlertType alertType, Donor.BloodGroup bloodGroup, Long componentTypeId);
}