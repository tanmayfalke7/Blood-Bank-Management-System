package org.backend.bbms.repositories;

import org.backend.bbms.entity.Hospital;
import org.backend.bbms.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Hospital Repository
 * Data access layer for Hospital entity
 */
@Repository
public interface HospitalRepository extends JpaRepository<Hospital, Long> {
    
    /**
     * Find hospital by associated user
     */
    Optional<Hospital> findByUser(User user);
    
    /**
     * Find hospital by user ID
     */
    Optional<Hospital> findByUser_UserId(Long userId);
    
    /**
     * Check if hospital exists for a user
     */
    boolean existsByUser(User user);
}
