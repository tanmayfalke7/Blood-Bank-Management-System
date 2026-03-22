package org.backend.bbms.repositories;

import org.backend.bbms.entity.Donor;
import org.backend.bbms.entity.StockThreshold;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockThresholdRepository extends JpaRepository<StockThreshold, Long> {
    
    Optional<StockThreshold> findByBloodGroupAndComponentTypeIsNull(Donor.BloodGroup bloodGroup);
    
    Optional<StockThreshold> findByBloodGroupAndComponentTypeComponentTypeId(
            Donor.BloodGroup bloodGroup, Long componentTypeId);
    
    List<StockThreshold> findByBloodGroup(Donor.BloodGroup bloodGroup);
    
    List<StockThreshold> findByComponentTypeComponentTypeId(Long componentTypeId);
    
    @Query("SELECT st FROM StockThreshold st WHERE st.componentType IS NULL ORDER BY st.bloodGroup")
    List<StockThreshold> findAllWholeBloodThresholds();
    
    @Query("SELECT st FROM StockThreshold st WHERE st.componentType.componentTypeId = :typeId ORDER BY st.bloodGroup")
    List<StockThreshold> findAllByComponentType(@Param("typeId") Long componentTypeId);
}
