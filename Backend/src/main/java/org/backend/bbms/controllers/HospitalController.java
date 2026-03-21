package org.backend.bbms.controllers;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.backend.bbms.entity.Hospital;
import org.backend.bbms.entity.User;
import org.backend.bbms.services.HospitalService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hospitals")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class HospitalController {

    private final HospitalService hospitalService;

    @PostMapping("/createHospital")
    public ResponseEntity<?> createHospital(
            @RequestBody Hospital hospital,
            HttpServletRequest request
    ) {
        User currentUser = (User) request.getAttribute("user");
        Hospital savedHospital = hospitalService.createHospital(hospital, currentUser);
        return ResponseEntity.status(201).body(savedHospital);
    }

    @GetMapping("/getAllHospitals")
    public ResponseEntity<List<Hospital>> getAllHospitals() {
        return ResponseEntity.status(200).body(hospitalService.getAllHospitals());
    }

    @GetMapping("/getById/{id}")
    public ResponseEntity<?> getHospitalById(@PathVariable Long id) {
        return ResponseEntity.status(200).body(hospitalService.getHospitalById(id));
    }

    @PutMapping("/updateHospital/{id}")
    public ResponseEntity<?> updateHospital(
            @PathVariable long id,
            @RequestBody Hospital hospital
    ) {
        Hospital updated = hospitalService.updateHospital(id, hospital);
        return ResponseEntity.status(200).body(updated);
    }

    @DeleteMapping("/deleteHospitalData/{id}")
    public ResponseEntity<?> deleteHospitalData(@PathVariable long id) {
        hospitalService.deleteHospital(id);
        return ResponseEntity.status(200).body("Hospital Deleted Successfully!");
    }
}

