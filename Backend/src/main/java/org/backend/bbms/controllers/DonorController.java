package org.backend.bbms.controllers;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.backend.bbms.DTO.DonorUpdateRequest;
import org.backend.bbms.entity.Donor;
import org.backend.bbms.entity.User;
import org.backend.bbms.services.DonorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/donors")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DonorController {
    private final DonorService donorService;


    @PostMapping("/createDonor")
    public ResponseEntity<?> createDonor(@RequestBody Donor donor, HttpServletRequest request){
        User currentUser = (User) request.getAttribute("user");
        Donor savedDonor = donorService.createDonor(donor, currentUser);
        return ResponseEntity.status(201).body(savedDonor);
    }

    @GetMapping("/getAllDonors")
    public ResponseEntity<List<Donor>> getAllDonor(){
        return ResponseEntity.status(200).body(donorService.getAllDonors());
    }

    @GetMapping("/getById/{id}")
    public ResponseEntity<?>getDonorById(@PathVariable Long id){
        return ResponseEntity.status(200).body(donorService.getDonorById(id));
    }

    @PutMapping("/updateDonor/{id}")
    public ResponseEntity<?>updateDonorData(@PathVariable long id, @RequestBody DonorUpdateRequest donor){
        Donor updatedDonor = donorService.updateDonor(id, donor);
        return ResponseEntity.status(200).body(updatedDonor);
    }

    @DeleteMapping("/deleteDonorData/{id}")
    public ResponseEntity<?> deleteDonorData(@PathVariable long id){
        donorService.deleteDonor(id);
        return ResponseEntity.status(200).body("Data of Donor Deleted Successfully!");
    }

    @GetMapping("/getElligibleDonors")
    public ResponseEntity<List<Donor>> getElligibleDonors(){
        return ResponseEntity.status(200).body(donorService.getByElligiblityDonors());
    }

    @GetMapping("/getByBloodGroup/{group}")
    public ResponseEntity<List<Donor>> getByBloodGroup(@PathVariable("group") Donor.BloodGroup bloodGroup){
        return ResponseEntity.status(200).body(donorService.getByBloodGroup(bloodGroup));
    }
}
