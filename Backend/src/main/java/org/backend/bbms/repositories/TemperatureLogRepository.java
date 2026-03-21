package org.backend.bbms.repositories;

import org.backend.bbms.entity.TemperatureLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TemperatureLogRepository extends JpaRepository<TemperatureLog, Long> {
    
    Page<TemperatureLog> findByStorageLocationStorageLocationId(Long storageLocationId, Pageable pageable);
    
    List<TemperatureLog> findByStorageLocationStorageLocationIdOrderByRecordedAtDesc(Long storageLocationId);
    
    List<TemperatureLog> findByIsDeviationTrue();
    
    List<TemperatureLog> findByIsDeviationTrueOrderByRecordedAtDesc();
    
    @Query("SELECT tl FROM TemperatureLog tl WHERE tl.isDeviation = true " +
           "AND tl.recordedAt BETWEEN :startDate AND :endDate ORDER BY tl.recordedAt DESC")
    List<TemperatureLog> findDeviationsBetween(@Param("startDate") LocalDateTime startDate, 
                                                @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT tl FROM TemperatureLog tl WHERE tl.storageLocation.storageLocationId = :locationId " +
           "AND tl.recordedAt BETWEEN :startDate AND :endDate ORDER BY tl.recordedAt DESC")
    List<TemperatureLog> findByLocationAndDateRange(@Param("locationId") Long locationId,
                                                     @Param("startDate") LocalDateTime startDate,
                                                     @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT tl FROM TemperatureLog tl ORDER BY tl.recordedAt DESC")
    List<TemperatureLog> findRecentLogs(Pageable pageable);
    
    @Query("SELECT COUNT(tl) FROM TemperatureLog tl WHERE tl.isDeviation = true " +
           "AND tl.recordedAt >= :startDate")
    long countDeviationsSince(@Param("startDate") LocalDateTime startDate);
    
    @Query("SELECT tl FROM TemperatureLog tl WHERE tl.storageLocation.storageLocationId = :locationId " +
           "ORDER BY tl.recordedAt DESC")
    List<TemperatureLog> findLatestByLocation(@Param("locationId") Long locationId, Pageable pageable);
}
