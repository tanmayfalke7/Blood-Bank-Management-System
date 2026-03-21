package org.backend.bbms.repositories;

import org.backend.bbms.entity.BloodRequest;
import org.backend.bbms.enums.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BloodRequestRepository
        extends JpaRepository<BloodRequest, Long> {

    List<BloodRequest> findByStatus(RequestStatus status);

    List<BloodRequest> findByHospital_HospitalId(Long hospitalId);

}