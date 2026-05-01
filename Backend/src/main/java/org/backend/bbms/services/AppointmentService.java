package org.backend.bbms.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backend.bbms.DTO.AppointmentDTO;
import org.backend.bbms.DTO.AppointmentRequest;
import org.backend.bbms.entity.Appointment;
import org.backend.bbms.entity.Donor;
import org.backend.bbms.entity.User;
import org.backend.bbms.exception.BadRequestException;
import org.backend.bbms.exception.ResourceNotFoundException;
import org.backend.bbms.repositories.AppointmentRepository;
import org.backend.bbms.repositories.DonorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DonorRepository donorRepository;

    @Transactional
    public AppointmentDTO createAppointment(AppointmentRequest request, User currentUser) {
        Donor donor = donorRepository.findByUserUserId(currentUser.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Donor profile not found"));

        if (donor.getBloodGroup() == null) {
            throw new BadRequestException("Please complete your donor profile with your blood group before booking");
        }

        LocalDate earliestAllowed = LocalDate.now().plusDays(1);
        if (donor.getLastDonationDate() != null) {
            LocalDate nextEligibleDate = donor.getLastDonationDate().plusDays(56);
            if (nextEligibleDate.isAfter(earliestAllowed)) {
                earliestAllowed = nextEligibleDate;
            }
        }

        if (request.getPreferredDate().isBefore(earliestAllowed)) {
            throw new BadRequestException("Earliest eligible appointment date is " + earliestAllowed);
        }

        Appointment appointment = Appointment.builder()
                .donor(donor)
                .preferredDate(request.getPreferredDate())
                .timeSlot(request.getTimeSlot())
                .location(request.getLocation().trim())
                .notes(request.getNotes() == null ? null : request.getNotes().trim())
                .status(Appointment.AppointmentStatus.REQUESTED)
                .build();

        Appointment saved = appointmentRepository.save(appointment);
        log.info("Appointment created for donor {} on {}", donor.getDonorId(), saved.getPreferredDate());
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<AppointmentDTO> getAppointmentsForCurrentDonor(User currentUser) {
        Donor donor = donorRepository.findByUserUserId(currentUser.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Donor profile not found"));
        return appointmentRepository.findByDonorDonorIdOrderByCreatedAtDesc(donor.getDonorId()).stream()
                .map(this::toDto)
                .toList();
    }

    private AppointmentDTO toDto(Appointment appointment) {
        return AppointmentDTO.builder()
                .appointmentId(appointment.getAppointmentId())
                .donorId(appointment.getDonor().getDonorId())
                .donorName(appointment.getDonor().getName())
                .preferredDate(appointment.getPreferredDate())
                .timeSlot(appointment.getTimeSlot())
                .location(appointment.getLocation())
                .notes(appointment.getNotes())
                .status(appointment.getStatus())
                .createdAt(appointment.getCreatedAt())
                .build();
    }
}
