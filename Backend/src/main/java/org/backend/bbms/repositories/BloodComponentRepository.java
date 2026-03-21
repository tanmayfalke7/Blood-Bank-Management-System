package org.backend.bbms.repositories;

import org.backend.bbms.entity.BloodComponent;
import org.backend.bbms.entity.Donor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BloodComponentRepository extends JpaRepository<BloodComponent, Long> {
    
    Optional<BloodComponent> findByComponentCode(String componentCode);
    
    boolean existsByComponentCode(String componentCode);
    
    List<BloodComponent> findByBloodUnitBloodUnitId(Long bloodUnitId);
    
    List<BloodComponent> findByComponentTypeComponentTypeId(Long componentTypeId);
    
    List<BloodComponent> findByStatus(BloodComponent.ComponentStatus status);
    
    List<BloodComponent> findByBloodGroup(Donor.BloodGroup bloodGroup);
    
    List<BloodComponent> findByBloodGroupAndStatus(Donor.BloodGroup bloodGroup, BloodComponent.ComponentStatus status);
    
    @Query("SELECT bc FROM BloodComponent bc WHERE bc.componentType.componentTypeId = :typeId AND bc.status = :status")
    List<BloodComponent> findByComponentTypeAndStatus(@Param("typeId") Long typeId, 
                                                       @Param("status") BloodComponent.ComponentStatus status);
    
    @Query("SELECT bc FROM BloodComponent bc WHERE bc.expiryDate <= :targetDate AND bc.status = 'AVAILABLE'")
    List<BloodComponent> findExpiringComponents(@Param("targetDate") LocalDate targetDate);
    
    @Query("SELECT bc FROM BloodComponent bc WHERE bc.separationDate BETWEEN :startDate AND :endDate")
    List<BloodComponent> findBySeparationDateRange(@Param("startDate") LocalDate startDate, 
                                                    @Param("endDate") LocalDate endDate);
    
    @Query("SELECT COUNT(bc) FROM BloodComponent bc WHERE bc.status = :status")
    long countByStatus(@Param("status") BloodComponent.ComponentStatus status);
    
    @Query("SELECT COUNT(bc) FROM BloodComponent bc WHERE bc.bloodGroup = :bloodGroup AND bc.status = 'AVAILABLE'")
    long countAvailableByBloodGroup(@Param("bloodGroup") Donor.BloodGroup bloodGroup);
    
    @Query("SELECT COUNT(bc) FROM BloodComponent bc WHERE bc.componentType.componentTypeId = :typeId AND bc.status = 'AVAILABLE'")
    long countAvailableByComponentType(@Param("typeId") Long typeId);
    
    @Query("SELECT bc FROM BloodComponent bc WHERE bc.bloodGroup = :bloodGroup AND bc.status = 'AVAILABLE' " +
           "ORDER BY bc.expiryDate ASC")
    List<BloodComponent> findAvailableByBloodGroupOrderByExpiryDate(@Param("bloodGroup") Donor.BloodGroup bloodGroup);

    // Expiry management queries
    List<BloodComponent> findByExpiryDateBeforeAndStatusNot(LocalDate date, BloodComponent.ComponentStatus status);
    
    List<BloodComponent> findByExpiryDateBeforeAndStatus(LocalDate date, BloodComponent.ComponentStatus status);
    
    List<BloodComponent> findByExpiryDateBetweenAndStatus(LocalDate startDate, LocalDate endDate, BloodComponent.ComponentStatus status);
    
    List<BloodComponent> findByStatusAndUpdatedAtBetween(BloodComponent.ComponentStatus status, LocalDateTime startDateTime, LocalDateTime endDateTime);
    
    List<BloodComponent> findByBloodGroupAndComponentType_ComponentTypeIdAndStatusOrderByExpiryDateAsc(
        Donor.BloodGroup bloodGroup, Long componentTypeId, BloodComponent.ComponentStatus status
    );
    
    int countByExpiryDateBetweenAndStatus(LocalDate startDate, LocalDate endDate, BloodComponent.ComponentStatus status);
    
    // Storage location queries
    List<BloodComponent> findByStorageLocationStorageLocationId(Long storageLocationId);
}