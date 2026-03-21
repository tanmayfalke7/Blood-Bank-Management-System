package org.backend.bbms.repositories;

import org.backend.bbms.entity.BloodUnit;
import org.backend.bbms.entity.BloodUnitHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BloodUnitHistoryRepository extends JpaRepository<BloodUnitHistory, Long> {

    List<BloodUnitHistory> findByBloodUnitOrderByChangedAtDesc(BloodUnit bloodUnit);

    List<BloodUnitHistory> findByBloodUnitBloodUnitIdOrderByChangedAtDesc(Long bloodUnitId);
}
