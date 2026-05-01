package org.backend.bbms.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.backend.bbms.DTO.ApiResponse;
import org.backend.bbms.DTO.AppointmentDTO;
import org.backend.bbms.DTO.AppointmentRequest;
import org.backend.bbms.entity.User;
import org.backend.bbms.services.AppointmentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    @PreAuthorize("hasRole('DONOR')")
    public ApiResponse<AppointmentDTO> createAppointment(@Valid @RequestBody AppointmentRequest request,
                                                         HttpServletRequest httpRequest) {
        User currentUser = (User) httpRequest.getAttribute("user");
        AppointmentDTO appointment = appointmentService.createAppointment(request, currentUser);
        return ApiResponse.success("Appointment requested successfully", appointment);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('DONOR')")
    public ApiResponse<List<AppointmentDTO>> getMyAppointments(HttpServletRequest httpRequest) {
        User currentUser = (User) httpRequest.getAttribute("user");
        return ApiResponse.success(
                "Appointments retrieved successfully",
                appointmentService.getAppointmentsForCurrentDonor(currentUser)
        );
    }
}
