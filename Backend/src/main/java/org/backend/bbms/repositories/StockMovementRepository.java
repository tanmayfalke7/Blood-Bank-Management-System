package org.backend.bbms.repositories;

import org.backend.bbms.entity.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    
    List<StockMovement> findByMovementType(StockMovement.MovementType movementType);
    
    List<StockMovement> findByBloodUnitBloodUnitId(Long bloodUnitId);
    
    List<StockMovement> findByComponentComponentId(Long componentId);
    
    @Query("SELECT sm FROM StockMovement sm WHERE sm.movementDate BETWEEN :startDate AND :endDate " +
           "ORDER BY sm.movementDate DESC, sm.movementTime DESC")
    List<StockMovement> findByMovementDateRange(@Param("startDate") LocalDate startDate, 
                                                 @Param("endDate") LocalDate endDate);
    
    @Query("SELECT sm FROM StockMovement sm WHERE sm.movementDate = :date " +
           "ORDER BY sm.movementTime DESC")
    List<StockMovement> findByMovementDate(@Param("date") LocalDate date);
    
    @Query("SELECT sm FROM StockMovement sm WHERE sm.performedBy.userId = :userId " +
           "ORDER BY sm.movementDate DESC, sm.movementTime DESC")
    List<StockMovement> findByPerformedBy(@Param("userId") Long userId);
    
    @Query("SELECT sm FROM StockMovement sm ORDER BY sm.movementDate DESC, sm.movementTime DESC")
    List<StockMovement> findAllOrderByDateDesc();
}
