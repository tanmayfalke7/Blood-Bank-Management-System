package org.backend.bbms.repositories;

import org.backend.bbms.entity.WastageRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface WastageRecordRepository extends JpaRepository<WastageRecord, Long> {

    // Find by date range
    Page<WastageRecord> findByWastageDateBetween(LocalDate startDate, LocalDate endDate, Pageable pageable);

    // Find by wastage reason
    Page<WastageRecord> findByWastageReason(WastageRecord.WastageReason reason, Pageable pageable);

    // Find by wastage reason and date range
    Page<WastageRecord> findByWastageReasonAndWastageDateBetween(
            WastageRecord.WastageReason reason, 
            LocalDate startDate, 
            LocalDate endDate, 
            Pageable pageable
    );

    // Find by blood unit
    List<WastageRecord> findByBloodUnit_BloodUnitId(Long bloodUnitId);

    // Find by component
    List<WastageRecord> findByComponent_ComponentId(Long componentId);

    // Count by date range
    @Query("SELECT COUNT(w) FROM WastageRecord w WHERE w.wastageDate BETWEEN :startDate AND :endDate")
    Long countByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // Sum quantity by date range
    @Query("SELECT COALESCE(SUM(w.quantityMl), 0) FROM WastageRecord w WHERE w.wastageDate BETWEEN :startDate AND :endDate")
    Integer sumQuantityByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // Sum cost by date range
    @Query("SELECT COALESCE(SUM(w.costValue), 0) FROM WastageRecord w WHERE w.wastageDate BETWEEN :startDate AND :endDate")
    BigDecimal sumCostByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // Group by wastage reason
    @Query("SELECT w.wastageReason as reason, COUNT(w) as count, " +
           "COALESCE(SUM(w.quantityMl), 0) as totalQuantity, " +
           "COALESCE(SUM(w.costValue), 0) as totalCost " +
           "FROM WastageRecord w " +
           "WHERE w.wastageDate BETWEEN :startDate AND :endDate " +
           "GROUP BY w.wastageReason")
    List<Object[]> groupByReason(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // Group by blood group
    @Query("SELECT COALESCE(w.bloodUnit.bloodGroup, w.component.bloodGroup) as bloodGroup, " +
           "COUNT(w) as count, " +
           "COALESCE(SUM(w.quantityMl), 0) as totalQuantity, " +
           "COALESCE(SUM(w.costValue), 0) as totalCost " +
           "FROM WastageRecord w " +
           "WHERE w.wastageDate BETWEEN :startDate AND :endDate " +
           "GROUP BY COALESCE(w.bloodUnit.bloodGroup, w.component.bloodGroup)")
    List<Object[]> groupByBloodGroup(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // Group by component type
    @Query("SELECT CASE " +
           "WHEN w.component IS NOT NULL THEN w.component.componentType.name " +
           "WHEN w.bloodUnit IS NOT NULL AND w.bloodUnit.isWholeBlood = true THEN 'Whole Blood' " +
           "ELSE 'Unknown' END as componentType, " +
           "COUNT(w) as count, " +
           "COALESCE(SUM(w.quantityMl), 0) as totalQuantity, " +
           "COALESCE(SUM(w.costValue), 0) as totalCost " +
           "FROM WastageRecord w " +
           "WHERE w.wastageDate BETWEEN :startDate AND :endDate " +
           "GROUP BY componentType")
    List<Object[]> groupByComponentType(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // Monthly trends
    @Query("SELECT FUNCTION('DATE_FORMAT', w.wastageDate, '%Y-%m') as month, " +
           "COUNT(w) as count, " +
           "COALESCE(SUM(w.quantityMl), 0) as totalQuantity, " +
           "COALESCE(SUM(w.costValue), 0) as totalCost " +
           "FROM WastageRecord w " +
           "WHERE w.wastageDate BETWEEN :startDate AND :endDate " +
           "GROUP BY month " +
           "ORDER BY month")
    List<Object[]> getMonthlyTrends(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // Recent wastage records
    @Query("SELECT w FROM WastageRecord w ORDER BY w.wastageDate DESC, w.createdAt DESC")
    Page<WastageRecord> findRecentWastage(Pageable pageable);

    // Find by disposed by user
    Page<WastageRecord> findByDisposedBy_UserId(Long userId, Pageable pageable);
    
    // Reports queries
    Long countByWastageDateBetween(LocalDate startDate, LocalDate endDate);
}
