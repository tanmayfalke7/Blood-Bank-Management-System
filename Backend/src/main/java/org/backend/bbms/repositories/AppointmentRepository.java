package org.backend.bbms.repositories;

import org.backend.bbms.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByDonorDonorIdOrderByCreatedAtDesc(Long donorId);
}
