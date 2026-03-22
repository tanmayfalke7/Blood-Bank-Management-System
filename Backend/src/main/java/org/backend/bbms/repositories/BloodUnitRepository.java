package org.backend.bbms.repositories;

import org.backend.bbms.entity.BloodUnit;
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
public interface BloodUnitRepository extends JpaRepository<BloodUnit, Long> {

    Optional<BloodUnit> findByBarcode(String barcode);

    List<BloodUnit> findByBloodGroup(Donor.BloodGroup bloodGroup);

    List<BloodUnit> findByStatus(BloodUnit.BloodUnitStatus status);

    List<BloodUnit> findByBloodGroupAndStatus(Donor.BloodGroup bloodGroup, BloodUnit.BloodUnitStatus status);

    List<BloodUnit> findByDonor(org.backend.bbms.entity.Donor donor);

    List<BloodUnit> findByDonorDonorId(Long donorId);

    List<BloodUnit> findByExpiryDateBefore(LocalDate date);

    List<BloodUnit> findByExpiryDateBetween(LocalDate startDate, LocalDate endDate);

    @Query("SELECT bu FROM BloodUnit bu WHERE bu.expiryDate <= :date AND bu.status IN ('AVAILABLE', 'RESERVED')")
    List<BloodUnit> findExpiringUnits(@Param("date") LocalDate date);

    @Query("SELECT bu FROM BloodUnit bu WHERE bu.collectionDate BETWEEN :startDate AND :endDate")
    List<BloodUnit> findByCollectionDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT COUNT(bu) FROM BloodUnit bu WHERE bu.status = :status")
    long countByStatus(@Param("status") BloodUnit.BloodUnitStatus status);

    @Query("SELECT COUNT(bu) FROM BloodUnit bu WHERE bu.bloodGroup = :bloodGroup AND bu.status = 'AVAILABLE'")
    long countAvailableByBloodGroup(@Param("bloodGroup") Donor.BloodGroup bloodGroup);

    boolean existsByBarcode(String barcode);

    // Expiry management queries
    List<BloodUnit> findByExpiryDateBeforeAndStatusNot(LocalDate date, BloodUnit.BloodUnitStatus status);
    
    List<BloodUnit> findByExpiryDateBeforeAndStatus(LocalDate date, BloodUnit.BloodUnitStatus status);
    
    List<BloodUnit> findByExpiryDateBetweenAndStatus(LocalDate startDate, LocalDate endDate, BloodUnit.BloodUnitStatus status);
    
    List<BloodUnit> findByStatusAndUpdatedAtBetween(BloodUnit.BloodUnitStatus status, LocalDateTime startDateTime, LocalDateTime endDateTime);
    
    List<BloodUnit> findByBloodGroupAndStatusAndIsWholeBloodOrderByExpiryDateAsc(
        Donor.BloodGroup bloodGroup, BloodUnit.BloodUnitStatus status, Boolean isWholeBlood
    );
    
    int countByExpiryDateBetweenAndStatus(LocalDate startDate, LocalDate endDate, BloodUnit.BloodUnitStatus status);
    
    // Storage location queries
    List<BloodUnit> findByStorageLocationStorageLocationId(Long storageLocationId);
    
    // Reports queries
    List<BloodUnit> findByCollectionDate(LocalDate collectionDate);
    
    List<BloodUnit> findByCollectionDateBetween(LocalDate startDate, LocalDate endDate);
}