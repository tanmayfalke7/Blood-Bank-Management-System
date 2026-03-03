package org.backend.bbms.repositories;

import org.backend.bbms.entity.Donor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DonorRepository extends JpaRepository<Donor, Long> {
    List<Donor> findByBloodGroup(Donor.BloodGroup bloodGroup);
    List<Donor> findByEligibleTrue();
}
