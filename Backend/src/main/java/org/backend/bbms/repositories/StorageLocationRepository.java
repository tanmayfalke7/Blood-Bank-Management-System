package org.backend.bbms.repositories;

import org.backend.bbms.entity.StorageLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StorageLocationRepository extends JpaRepository<StorageLocation, Long> {
    
    Optional<StorageLocation> findByLocationCode(String locationCode);
    
    boolean existsByLocationCode(String locationCode);
    
    List<StorageLocation> findByLocationType(StorageLocation.LocationType locationType);
    
    List<StorageLocation> findByEquipmentStatus(StorageLocation.EquipmentStatus equipmentStatus);
    
    @Query("SELECT sl FROM StorageLocation sl WHERE sl.locationType = :type AND sl.equipmentStatus = 'OPERATIONAL' " +
           "AND sl.currentOccupancy < sl.capacityUnits ORDER BY sl.currentOccupancy ASC")
    List<StorageLocation> findAvailableLocationsByType(@Param("type") StorageLocation.LocationType type);
    
    @Query("SELECT sl FROM StorageLocation sl WHERE sl.equipmentStatus = 'OPERATIONAL'")
    List<StorageLocation> findAllOperational();
    
    @Query("SELECT COUNT(sl) FROM StorageLocation sl WHERE sl.equipmentStatus = :status")
    long countByEquipmentStatus(@Param("status") StorageLocation.EquipmentStatus status);
    
    @Query("SELECT SUM(sl.capacityUnits) FROM StorageLocation sl")
    Integer getTotalCapacity();
    
    @Query("SELECT SUM(sl.currentOccupancy) FROM StorageLocation sl")
    Integer getTotalOccupancy();
    
    @Query("SELECT sl FROM StorageLocation sl WHERE (sl.currentOccupancy * 100.0 / sl.capacityUnits) >= :percentage " +
           "AND sl.equipmentStatus = 'OPERATIONAL' ORDER BY (sl.currentOccupancy * 100.0 / sl.capacityUnits) DESC")
    List<StorageLocation> findLocationsNearCapacity(@Param("percentage") double percentage);
}
