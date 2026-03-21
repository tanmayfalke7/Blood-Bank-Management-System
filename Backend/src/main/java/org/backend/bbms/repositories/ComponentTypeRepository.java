package org.backend.bbms.repositories;

import org.backend.bbms.entity.ComponentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComponentTypeRepository extends JpaRepository<ComponentType, Long> {
    
    Optional<ComponentType> findByName(String name);
    
    boolean existsByName(String name);
    
    List<ComponentType> findByIsActive(Boolean isActive);
    
    @Query("SELECT ct FROM ComponentType ct WHERE ct.isActive = true ORDER BY ct.name")
    List<ComponentType> findAllActive();
}
