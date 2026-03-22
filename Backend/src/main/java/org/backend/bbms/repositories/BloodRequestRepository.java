package org.backend.bbms.repositories;

import org.backend.bbms.entity.BloodRequest;
import org.backend.bbms.entity.Hospital;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BloodRequestRepository extends JpaRepository<BloodRequest, Long> {
    
    /**
     * Find blood requests by hospital ID
     */
    List<BloodRequest> findByHospital_HospitalId(Long hospitalId);
    
    /**
     * Find blood requests by hospital
     */
    List<BloodRequest> findByHospital(Hospital hospital);
    
    /**
     * Find blood requests by status
     */
    List<BloodRequest> findByStatus(String status);
    
    /**
     * Find blood requests by blood group
     */
    List<BloodRequest> findByBloodGroup(String bloodGroup);
}
